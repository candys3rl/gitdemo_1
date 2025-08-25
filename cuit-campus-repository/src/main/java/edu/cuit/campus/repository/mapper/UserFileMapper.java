package edu.cuit.campus.repository.mapper;

import edu.cuit.campus.entity.po.UserFile;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;
@Mapper
public interface UserFileMapper {
    int insert(UserFile file);
    int deleteById(Long fileId);
    List<UserFile> selectByUserId(Long userId);
    UserFile selectByIdAndUser(@Param("fileId") Long fileId,
                               @Param("userId") Long userId);

    // 新增收藏功能相关方法
    int updateFavoriteStatus(@Param("fileId") Long fileId,
                             @Param("userId") Long userId,
                             @Param("isFavorite") Boolean isFavorite);

    List<UserFile> selectFavoritesByUserId(Long userId);

    // 新增回收站功能相关方法
    List<UserFile> selectByUserIdAndStatus(@Param("userId") Long userId,
                                           @Param("isDeleted") Boolean isDeleted);

    UserFile selectByIdAndUserAndStatus(@Param("fileId") Long fileId,
                                        @Param("userId") Long userId,
                                        @Param("isDeleted") Boolean isDeleted);

    int updateDeleteStatus(@Param("fileId") Long fileId,
                           @Param("userId") Long userId,
                           @Param("isDeleted") Boolean isDeleted,
                           @Param("deletedAt") java.util.Date deletedAt);



}