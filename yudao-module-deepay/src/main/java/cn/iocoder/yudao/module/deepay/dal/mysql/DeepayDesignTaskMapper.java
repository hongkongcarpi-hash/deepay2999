package cn.iocoder.yudao.module.deepay.dal.mysql;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.deepay.dal.dataobject.DeepayDesignTaskDO;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import org.apache.ibatis.annotations.Mapper;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 内部设计任务 Mapper（Phase 7 工厂大脑）。
 */
@Mapper
public interface DeepayDesignTaskMapper extends BaseMapperX<DeepayDesignTaskDO> {

    /** 查询待处理的设计任务（PENDING 状态，按创建时间降序）。 */
    default List<DeepayDesignTaskDO> selectPending() {
        return selectList(new LambdaQueryWrapper<DeepayDesignTaskDO>()
                .eq(DeepayDesignTaskDO::getStatus, "PENDING")
                .orderByDesc(DeepayDesignTaskDO::getCreatedAt));
    }

    /** 查询指定品类的最新设计任务（用于去重：同品类今天已有任务则跳过）。 */
    default DeepayDesignTaskDO selectLatestByCategory(String category) {
        return selectOne(new LambdaQueryWrapper<DeepayDesignTaskDO>()
                .eq(DeepayDesignTaskDO::getCategory, category)
                .orderByDesc(DeepayDesignTaskDO::getCreatedAt)
                .last("LIMIT 1"));
    }

    /** 将任务状态更新为 DESIGNING（设计中）。 */
    default void markDesigning(Long id) {
        update(null, new LambdaUpdateWrapper<DeepayDesignTaskDO>()
                .eq(DeepayDesignTaskDO::getId, id)
                .set(DeepayDesignTaskDO::getStatus, "DESIGNING")
                .set(DeepayDesignTaskDO::getUpdatedAt, LocalDateTime.now()));
    }

    /** 将任务状态更新为 DONE（已完成）。 */
    default void markDone(Long id) {
        update(null, new LambdaUpdateWrapper<DeepayDesignTaskDO>()
                .eq(DeepayDesignTaskDO::getId, id)
                .set(DeepayDesignTaskDO::getStatus, "DONE")
                .set(DeepayDesignTaskDO::getUpdatedAt, LocalDateTime.now()));
    }

}
