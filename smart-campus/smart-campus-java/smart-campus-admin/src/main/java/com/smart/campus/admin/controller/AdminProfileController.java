package com.smart.campus.admin.controller;

import com.smart.campus.admin.biz.AdminProfileBiz;
import com.smart.campus.admin.entity.dto.AdminPasswordUpdateDTO;
import com.smart.campus.admin.entity.dto.AdminProfileUpdateDTO;
import com.smart.campus.admin.entity.vo.AdminAvatarVO;
import com.smart.campus.admin.entity.vo.AdminProfileVO;
import com.smart.campus.admin.entity.vo.AvatarFileAdminVO;
import com.smart.campus.controller.ABaseController;
import com.smart.campus.entity.vo.ResponseVo;
import com.smart.campus.exception.BusinessException;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

/**
 * 管理端个人中心接口
 * 模块前缀 adminProfile：个人资料 / 密码修改 / 头像上传与访问。
 * 面向所有已登录的管理员与教师，不绑定菜单权限编码（登录态由拦截器统一校验）。
 */
@RestController
@RequestMapping("/adminProfile")
@Validated
public class AdminProfileController extends ABaseController {

    @Resource
    private AdminProfileBiz adminProfileBiz;

    /**
     * 当前登录用户的个人中心资料
     */
    @GetMapping("getProfile")
    public ResponseVo<AdminProfileVO> getProfile() throws BusinessException {
        return getSuccessResponseVo(adminProfileBiz.getProfile());
    }

    /**
     * 修改个人资料
     */
    @PostMapping("updateProfile")
    public ResponseVo<Void> updateProfile(@RequestBody @Valid AdminProfileUpdateDTO bean)
            throws BusinessException {
        adminProfileBiz.updateProfile(bean);
        return getSuccessResponseVo(null);
    }

    /**
     * 修改登录密码
     */
    @PostMapping("updatePassword")
    public ResponseVo<Void> updatePassword(@RequestBody @Valid AdminPasswordUpdateDTO bean)
            throws BusinessException {
        adminProfileBiz.updatePassword(bean);
        return getSuccessResponseVo(null);
    }

    /**
     * 上传头像图片
     */
    @PostMapping("uploadAvatar")
    public ResponseVo<AdminAvatarVO> uploadAvatar(
            @RequestParam(value = "file", required = false) MultipartFile file) throws BusinessException {
        return getSuccessResponseVo(adminProfileBiz.uploadAvatar(file));
    }

    /**
     * 读取头像图片（内联图片，前端可直接作为 el-avatar 地址加载）
     */
    @GetMapping("avatar/{fileName:.+}")
    public ResponseEntity<org.springframework.core.io.Resource> avatar(@PathVariable("fileName") String fileName)
            throws BusinessException {
        AvatarFileAdminVO avatarFile = adminProfileBiz.getAvatarFile(fileName);
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(avatarFile.getContentType()))
                .body(avatarFile.getResource());
    }
}
