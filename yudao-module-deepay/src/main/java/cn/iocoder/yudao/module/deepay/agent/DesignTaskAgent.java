package cn.iocoder.yudao.module.deepay.agent;

import cn.iocoder.yudao.module.deepay.dal.dataobject.DeepayDesignTaskDO;
import cn.iocoder.yudao.module.deepay.dal.mysql.DeepayDesignTaskMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * DesignTaskAgent — 工厂大脑：内部选款决策层（Phase 7）。
 *
 * <h3>这是什么</h3>
 * <p>不是客户选款系统，不是电商展示，而是设计团队内部用来决定
 * <b>"下一批要做什么款"</b> 的决策引擎。</p>
 *
 * <h3>完整流程</h3>
 * <pre>
 * TrendAgent（内部热销数据）
 *    ↓
 * filterByCategory（❗只留本行业品类）
 *    ↓
 * filterByBrandLevel（❗过滤低质量条目，soldCount &lt; {@value #MIN_BRAND_QUALITY_THRESHOLD}）
 *    ↓
 * selectTop（前 {@value #TOP_N} 热销）
 *    ↓
 * buildPrompt（融合 S 级品牌参考语言）
 *    ↓
 * save deepay_design_task（PENDING）
 *    ↓
 * ctx.referenceImages = top items' imageUrls
 * ctx.stylePrompt     = rich design prompt
 * ctx.designTaskId    = saved task ID
 * </pre>
 *
 * <h3>设计任务 Prompt 示例（外套 / EU 市场）</h3>
 * <pre>
 * 男装 外套 极简风 欧美市场
 *
 * 融合：
 * - 内部爆款轮廓（10款热销参考）
 * - Balenciaga 设计语言
 * - ZARA 可量产结构
 * - Shein 爆款元素
 *
 * 要求：
 * - 宽松版型
 * - 深色系
 * - 可量产
 * - 成本可控
 * - 有差异化
 *
 * 生成3款设计图
 * </pre>
 *
 * <h3>两大过滤规则</h3>
 * <ol>
 *   <li><b>品类过滤</b>：{@code if item.category != ctx.category → drop}（外套行业不混入内裤趋势）</li>
 *   <li><b>品牌等级过滤</b>：{@code if soldCount < MIN_BRAND_QUALITY_THRESHOLD → drop}（低质量数据不做参考）</li>
 * </ol>
 *
 * <h3>S级参考品牌（第一版写死）</h3>
 * <p>ZARA / H&amp;M / Nike / Adidas / Balenciaga / Gucci / Prada / Shein
 * — 按品类自动匹配最相关的 2~3 个品牌，嵌入 Prompt 设计语言描述，不调用任何外部 API。</p>
 */
@Component
public class DesignTaskAgent implements Agent {

    private static final Logger log = LoggerFactory.getLogger(DesignTaskAgent.class);

    /** 最少销量：低于此阈值视为低品牌等级，不做参考 */
    static final int MIN_BRAND_QUALITY_THRESHOLD = 5;

    /** 每次设计任务最多选取的趋势参考数量 */
    static final int TOP_N = 10;

    // ====================================================================
    // S 级参考品牌（第一版写死，不调用外部 API）
    // ====================================================================

    /**
     * 全部 S 级参考品牌（来自 Phase 6-7 品牌推荐名单）。
     * 按品类分组映射，最多选 3 个嵌入 Prompt。
     */
    private static final java.util.Map<String, List<String>> BRANDS_BY_CATEGORY;

    static {
        BRANDS_BY_CATEGORY = new java.util.HashMap<>();
        // 外套 / 大衣 / 夹克
        BRANDS_BY_CATEGORY.put("外套",   Arrays.asList("Balenciaga", "ZARA", "Gucci"));
        BRANDS_BY_CATEGORY.put("大衣",   Arrays.asList("Prada", "Gucci", "H&M"));
        BRANDS_BY_CATEGORY.put("夹克",   Arrays.asList("ZARA", "H&M", "Balenciaga"));
        // 运动 / 休闲
        BRANDS_BY_CATEGORY.put("T恤",    Arrays.asList("Nike", "Adidas", "ZARA"));
        BRANDS_BY_CATEGORY.put("运动装",  Arrays.asList("Nike", "Adidas", "Shein"));
        // 快时尚 / 连衣裙
        BRANDS_BY_CATEGORY.put("连衣裙",  Arrays.asList("Shein", "ZARA", "H&M"));
        BRANDS_BY_CATEGORY.put("裙子",   Arrays.asList("ZARA", "H&M", "Shein"));
        // 裤子
        BRANDS_BY_CATEGORY.put("裤子",   Arrays.asList("ZARA", "H&M", "Adidas"));
        // 内衣 / 内裤
        BRANDS_BY_CATEGORY.put("内裤",   Arrays.asList("Shein", "H&M", "ZARA"));
        BRANDS_BY_CATEGORY.put("内衣",   Arrays.asList("Shein", "H&M", "Gucci"));
        // 上衣
        BRANDS_BY_CATEGORY.put("上衣",   Arrays.asList("ZARA", "H&M", "Nike"));
    }

    /** 全品牌兜底（无品类匹配时使用） */
    private static final List<String> DEFAULT_BRANDS = Arrays.asList("ZARA", "H&M", "Balenciaga");

    // ====================================================================
    // 依赖注入
    // ====================================================================

    /** TrendAgent 提供内部热销数据；若 ctx.trendItems 已有数据则跳过 */
    @Resource private TrendAgent              trendAgent;
    @Resource private DeepayDesignTaskMapper  designTaskMapper;

    // ====================================================================
    // Agent.run
    // ====================================================================

    @Override
    public Context run(Context ctx) {
        log.info("[DesignTaskAgent] START category={} market={}", ctx.category, ctx.market);

        // 1. 确保趋势数据已加载
        List<TrendItem> trendItems = ensureTrendItems(ctx);
        int totalCount = trendItems.size();

        // 2. 双重过滤
        List<TrendItem> filtered = filterByCategory(trendItems, ctx.category);
        filtered = filterByBrandLevel(filtered);
        int filteredCount = filtered.size();

        log.info("[DesignTaskAgent] 过滤结果 total={} afterFilter={} category={}",
                totalCount, filteredCount, ctx.category);

        // 3. 取前 TOP_N（按 soldCount 降序）
        List<TrendItem> top = selectTop(filtered, TOP_N);

        // 4. 写入 referenceImages
        List<String> refImages = top.stream()
                .map(TrendItem::getImageUrl)
                .filter(StringUtils::hasText)
                .collect(Collectors.toList());

        if (!refImages.isEmpty()) {
            ctx.referenceImages = refImages;
        }
        // trendItems 回写（后续 StyleEngine 可消费）
        if (!top.isEmpty()) {
            ctx.trendItems = top;
        }

        // 5. 构建富 Prompt
        String prompt = buildPrompt(ctx, top);
        ctx.stylePrompt = prompt;

        // 6. 持久化设计任务
        Long taskId = saveDesignTask(ctx, prompt, refImages, totalCount, filteredCount);
        ctx.designTaskId = taskId;

        log.info("[DesignTaskAgent] DONE taskId={} refImages={} promptLen={}",
                taskId, refImages.size(), prompt.length());
        return ctx;
    }

    // ====================================================================
    // 过滤逻辑（必须加）
    // ====================================================================

    /**
     * 品类过滤：只保留与 ctx.category 匹配的趋势条目。
     * <pre>if (!item.category.equals(ctx.category)) drop;</pre>
     * ctx.category 为空时放行全部（无品类限制场景）。
     */
    List<TrendItem> filterByCategory(List<TrendItem> items, String targetCategory) {
        if (!StringUtils.hasText(targetCategory)) {
            return items;
        }
        List<TrendItem> result = items.stream()
                .filter(item -> targetCategory.equals(item.getCategory()))
                .collect(Collectors.toList());

        if (result.isEmpty() && !items.isEmpty()) {
            // 无匹配时降级：不过滤（避免设计任务空图），但告警
            log.warn("[DesignTaskAgent] 品类过滤后无数据，降级放行全部 category={}", targetCategory);
            return items;
        }
        return result;
    }

    /**
     * 品牌等级过滤：soldCount &lt; {@value #MIN_BRAND_QUALITY_THRESHOLD} 视为低质量，丢弃。
     * <pre>if (item.brandLevel == "LOW") drop;</pre>
     */
    List<TrendItem> filterByBrandLevel(List<TrendItem> items) {
        List<TrendItem> result = items.stream()
                .filter(item -> {
                    int soldCount = item.getSoldCount() != null ? item.getSoldCount() : 0;
                    return soldCount >= MIN_BRAND_QUALITY_THRESHOLD;
                })
                .collect(Collectors.toList());

        if (result.isEmpty() && !items.isEmpty()) {
            // 全部质量不足时降级放行，但告警
            log.warn("[DesignTaskAgent] 品牌等级过滤后无数据（全部 soldCount<{}），降级放行",
                    MIN_BRAND_QUALITY_THRESHOLD);
            return items;
        }
        return result;
    }

    // ====================================================================
    // Prompt 构建（核心）
    // ====================================================================

    /**
     * 构建给 AI / 设计师的完整设计方向指令。
     *
     * <p>输出示例：
     * <pre>
     * 男装 外套 极简风 欧美市场
     *
     * 【本次开发方向】
     * 行业：外套
     * 风格：MINIMAL（极简）
     * 市场：欧洲（EU）
     *
     * 参考来源：
     * - 内部爆款（10款热销参考）
     * - Balenciaga 设计语言
     * - ZARA 可量产结构
     * - Shein 爆款元素
     *
     * 要求：
     * - 宽松版型
     * - 深色系
     * - 可量产
     * - 成本可控
     * - 有差异化
     *
     * 生成3款设计图
     * </pre>
     * </p>
     */
    String buildPrompt(Context ctx, List<TrendItem> top) {
        String category   = StringUtils.hasText(ctx.category) ? ctx.category : ctx.keyword;
        String style      = resolveStyleLabel(ctx);
        String marketLabel = resolveMarketLabel(ctx.market);
        String genderLabel = resolveGenderLabel(ctx.gender);
        List<String> brands = resolveBrands(category);

        StringBuilder sb = new StringBuilder();

        // 标题行
        if (StringUtils.hasText(genderLabel)) {
            sb.append(genderLabel).append(" ");
        }
        if (StringUtils.hasText(category)) {
            sb.append(category).append(" ");
        }
        if (StringUtils.hasText(style)) {
            sb.append(style).append(" ");
        }
        if (StringUtils.hasText(marketLabel)) {
            sb.append(marketLabel);
        }
        sb.append("\n\n");

        // 开发方向
        sb.append("【本次开发方向】\n");
        if (StringUtils.hasText(category))   sb.append("行业：").append(category).append("\n");
        if (StringUtils.hasText(style))      sb.append("风格：").append(style).append("\n");
        if (StringUtils.hasText(marketLabel)) sb.append("市场：").append(marketLabel).append("\n");
        sb.append("\n");

        // 参考来源
        sb.append("参考来源：\n");
        sb.append("- 内部爆款（").append(top.size()).append("款热销参考）\n");
        for (String brand : brands) {
            sb.append("- ").append(brand).append(brandDescription(brand)).append("\n");
        }
        sb.append("\n");

        // 设计要求
        sb.append("要求：\n");
        sb.append("- 可量产\n");
        sb.append("- 成本可控\n");
        sb.append("- 有差异化\n");
        appendCategoryRequirements(sb, category);
        sb.append("\n");

        sb.append("生成3款设计图");

        return sb.toString().trim();
    }

    // ====================================================================
    // 内部工具
    // ====================================================================

    private List<TrendItem> ensureTrendItems(Context ctx) {
        if (ctx.trendItems != null && !ctx.trendItems.isEmpty()) {
            return ctx.trendItems;
        }
        // trendItems 为空时调用 TrendAgent 填充
        try {
            trendAgent.run(ctx);
        } catch (Exception e) {
            log.warn("[DesignTaskAgent] TrendAgent 调用异常，继续执行", e);
        }
        return ctx.trendItems != null ? ctx.trendItems : Collections.emptyList();
    }

    private List<TrendItem> selectTop(List<TrendItem> items, int n) {
        return items.stream()
                .sorted((a, b) -> {
                    int sa = a.getSoldCount() != null ? a.getSoldCount() : 0;
                    int sb = b.getSoldCount() != null ? b.getSoldCount() : 0;
                    return Integer.compare(sb, sa);
                })
                .limit(n)
                .collect(Collectors.toList());
    }

    private Long saveDesignTask(Context ctx, String prompt, List<String> refImages,
                                int totalCount, int filteredCount) {
        try {
            DeepayDesignTaskDO task = new DeepayDesignTaskDO();
            task.setCategory(ctx.category);
            task.setStyle(ctx.style);
            task.setMarket(ctx.market);
            task.setGender(ctx.gender);
            task.setReferenceImages(toJsonArray(refImages));
            task.setPrompt(prompt);
            task.setTrendCount(totalCount);
            task.setFilteredCount(filteredCount);
            task.setStatus("PENDING");
            task.setCreatedAt(LocalDateTime.now());
            designTaskMapper.insert(task);
            return task.getId();
        } catch (Exception e) {
            log.warn("[DesignTaskAgent] 保存设计任务失败，不影响主流程", e);
            return null;
        }
    }

    /** 将 URL 列表转为简单 JSON 数组字符串（避免引入额外 JSON 库依赖）。 */
    private String toJsonArray(List<String> urls) {
        if (urls == null || urls.isEmpty()) {
            return "[]";
        }
        return "[" + urls.stream()
                .map(u -> "\"" + u.replace("\"", "\\\"") + "\"")
                .collect(Collectors.joining(",")) + "]";
    }

    private List<String> resolveBrands(String category) {
        if (!StringUtils.hasText(category)) {
            return DEFAULT_BRANDS;
        }
        for (java.util.Map.Entry<String, List<String>> entry : BRANDS_BY_CATEGORY.entrySet()) {
            if (category.contains(entry.getKey()) || entry.getKey().contains(category)) {
                return entry.getValue();
            }
        }
        return DEFAULT_BRANDS;
    }

    private String brandDescription(String brand) {
        switch (brand) {
            case "Balenciaga": return " 设计语言";
            case "Gucci":      return " 高端感";
            case "Prada":      return " 结构美学";
            case "ZARA":       return " 可量产结构";
            case "H&M":        return " 平价高颜值";
            case "Nike":       return " 功能设计";
            case "Adidas":     return " 运动美学";
            case "Shein":      return " 爆款元素";
            default:           return " 设计参考";
        }
    }

    private String resolveStyleLabel(Context ctx) {
        if (StringUtils.hasText(ctx.stylePrompt)) return ctx.stylePrompt;
        if (StringUtils.hasText(ctx.style)) {
            switch (ctx.style.toUpperCase()) {
                case "MINIMAL":   return "极简风";
                case "SEXY":      return "性感风";
                case "CASUAL":    return "休闲风";
                case "SPORT":     return "运动风";
                case "LUXURY":    return "轻奢风";
                case "WORKWEAR":  return "工装风";
                case "STREETWEAR": return "街头风";
                default: return ctx.style;
            }
        }
        return "";
    }

    private String resolveMarketLabel(String market) {
        if (!StringUtils.hasText(market)) return "";
        switch (market.toUpperCase()) {
            case "EU": return "欧美市场";
            case "US": return "北美市场";
            case "ME": return "中东市场";
            case "CN": return "国内市场";
            default:   return market + "市场";
        }
    }

    private String resolveGenderLabel(String gender) {
        if (!StringUtils.hasText(gender)) return "";
        switch (gender.toUpperCase()) {
            case "MALE":   return "男装";
            case "FEMALE": return "女装";
            case "UNISEX": return "男女同款";
            default:       return "";
        }
    }

    private void appendCategoryRequirements(StringBuilder sb, String category) {
        if (!StringUtils.hasText(category)) return;
        if (category.contains("外套") || category.contains("大衣")) {
            sb.append("- 宽松版型\n- 深色系优先\n");
        } else if (category.contains("内裤") || category.contains("内衣")) {
            sb.append("- 贴身舒适\n- 简洁配色\n");
        } else if (category.contains("连衣裙") || category.contains("裙")) {
            sb.append("- 修身或宽松可选\n- 女性化细节\n");
        } else if (category.contains("裤")) {
            sb.append("- 版型清晰\n- 日常百搭\n");
        } else if (category.contains("T恤") || category.contains("上衣")) {
            sb.append("- 简洁图案\n- 百搭配色\n");
        }
    }

    private LocalDateTime now() {
        return LocalDateTime.now();
    }

}
