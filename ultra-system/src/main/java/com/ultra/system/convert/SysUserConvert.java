package com.ultra.system.convert;

import com.ultra.common.core.domain.entity.SysUser;
import com.ultra.system.domain.vo.UserVo;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.ReportingPolicy;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * 用户对象转换器
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING,
        unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface SysUserConvert {

    /**
     * 获取单例实例 (保留此字段以便在非 Spring 上下文或工具类中使用)
     */
    SysUserConvert INSTANCE = Mappers.getMapper(SysUserConvert.class);

    /**
     * Entity -> VO
     * 特殊映射：将 SysUser 中的级联对象 dept 里的 deptName 映射到 UserVo 的 deptName 字段
     * MapStruct 会自动生成判空逻辑：if (entity.getDept() != null) ...
     */
    @Mapping(source = "dept.deptName", target = "deptName")
    UserVo toVo(SysUser entity);

    /**
     * EntityList -> VoList
     * MapStruct 会自动实现循环逻辑，内部调用上面的 toVo
     */
    List<UserVo> toVoList(List<SysUser> list);
}