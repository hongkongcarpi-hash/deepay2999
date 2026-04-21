package cn.iocoder.yudao.module.deepay.dal.dataobject;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 内部设计任务表 deepay_design_task（Phase 7 工厂大脑）。
 *
 * <p><b>这不是客户系统，也不是电商商品。</b><br>
 * 这是设计团队内部用来决定"下一批要做什么款"的工作任务单。</p>
 *
 * <h3>生命周期</h3>
 * <pre>
 *   PENDING   — DesignTaskAgent 生成，等待 AI / 设计师
 *   DESIGNING — DesignAgent 正在出图
 *   DONE      — 至少一张设计图已生成，可流入 ProductAgent
 * </pre>
 *
 * <h3>典型内容</h3>
 * <pre>
 *   category         = "外套"
 *   style            = "MINIMAL"
 *   market           = "EU"
 *   reference_images = ["cdn/coat1.jpg", "cdn/coat2.jpg", ...]  // 10 张内部热销参考图
 *   prompt           = "男装 外套 极简风 欧美市场 ..."
 *   status           = "PENDING"
 * </pre>
 */
@TableName("deepay_design_task")
@Data
public class DeepayDesignTaskDO {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 品类（外套 / 内裤 / 连衣裙 / 裤子 / 上衣等） */
    private String category;

    /** 主风格标签（MINIMAL / SEXY / CASUAL / SPORT / LUXURY） */
    private String style;

    /** 目标市场（CN / EU / US / ME） */
    private String market;

    /** 目标性别（MALE / FEMALE / UNISEX） */
    private String gender;

    /**
     * 参考图 JSON 数组（内部热销款 CDN 图片地址，最多 10 张）。
     * 格式：{@code ["url1","url2",...]}
     */
    private String referenceImages;

    /**
     * 设计 Prompt（完整指令，直接发给 FluxService / 设计师）。
     * <pre>
     * 示例：
     *   男装 外套 极简风 欧美市场
     *
     *   融合：
     *   - 内部爆款轮廓
     *   - Balenciaga 设计感
     *   - Zara 可量产结构
     *
     *   要求：宽松版型，深色系，可量产，成本可控，有差异化
     *
     *   生成3款设计图
     * </pre>
     */
    private String prompt;

    /** 初始趋势条目数（过滤前，调试用） */
    private Integer trendCount;

    /** 过滤后剩余数（品类 + 品牌等级双重过滤后） */
    private Integer filteredCount;

    /**
     * 状态。
     * <ul>
     *   <li>{@code PENDING}   — 等待 AI / 设计师介入</li>
     *   <li>{@code DESIGNING} — 出图中</li>
     *   <li>{@code DONE}      — 已出图</li>
     * </ul>
     */
    private String status;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

}
