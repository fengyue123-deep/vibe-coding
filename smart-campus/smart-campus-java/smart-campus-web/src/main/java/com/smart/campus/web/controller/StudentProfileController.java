package com.smart.campus.web.controller;

import com.smart.campus.controller.ABaseController;
import com.smart.campus.entity.vo.ResponseVo;
import com.smart.campus.exception.BusinessException;
import com.smart.campus.web.biz.StudentProfileWebBiz;
import com.smart.campus.web.entity.dto.StudentPasswordUpdateWebDTO;
import com.smart.campus.web.entity.dto.StudentProfileUpdateWebDTO;
import com.smart.campus.web.entity.vo.ResourceFileWebVO;
import com.smart.campus.web.entity.vo.StudentAvatarWebVO;
import com.smart.campus.web.entity.vo.StudentProfileWebVO;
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
 * 学生端个人中心接口
 * 模块前缀 studentProfile：个人资料 / 密码修改 / 头像上传与访问。
 */
@RestController
@RequestMapping("/studentProfile")
@Validated
public class StudentProfileController extends ABaseController {

    @Resource
    private StudentProfileWebBiz studentProfileWebBiz;

    /**
     * 当前学生的个人中心资料（基本信息 + 学籍信息 + 学习成就）
     */
    @GetMapping("getProfile")
    public ResponseVo<StudentProfileWebVO> getProfile() throws BusinessException {
        return getSuccessResponseVo(studentProfileWebBiz.getProfile());
    }

    /**
     * 修改个人资料
     */
    @PostMapping("updateProfile")
    public ResponseVo<Void> updateProfile(@RequestBody @Valid StudentProfileUpdateWebDTO bean)
            throws BusinessException {
        studentProfileWebBiz.updateProfile(bean);
        return getSuccessResponseVo(null);
    }

    /**
     * 修改登录密码
     */
    @PostMapping("updatePassword")
    public ResponseVo<Void> updatePassword(@RequestBody @Valid StudentPasswordUpdateWebDTO bean)
            throws BusinessException {
        studentProfileWebBiz.updatePassword(bean);
        return getSuccessResponseVo(null);
    }

    /**
     * 上传头像图片
     */
    @PostMapping("uploadAvatar")
    public ResponseVo<StudentAvatarWebVO> uploadAvatar(
            @RequestParam(value = "file", required = false) MultipartFile file) throws BusinessException {
        return getSuccessResponseVo(studentProfileWebBiz.uploadAvatar(file));
    }

    /**
     * 读取头像图片（内联图片，前端可直接作为 el-avatar 地址加载）
     */
    @GetMapping("avatar/{fileName:.+}")
    public ResponseEntity<org.springframework.core.io.Resource> avatar(@PathVariable("fileName") String fileName)
            throws BusinessException {
        ResourceFileWebVO avatarFile = studentProfileWebBiz.getAvatarFile(fileName);
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(avatarFile.getContentType()))
                .body(avatarFile.getResource());
    }
}
