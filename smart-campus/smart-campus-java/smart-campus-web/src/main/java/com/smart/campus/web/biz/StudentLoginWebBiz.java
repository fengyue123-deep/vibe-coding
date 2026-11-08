package com.smart.campus.web.biz;

import com.smart.campus.entity.po.ClassInfo;
import com.smart.campus.entity.po.Student;
import com.smart.campus.entity.po.SysUser;
import com.smart.campus.entity.query.ClassInfoQuery;
import com.smart.campus.entity.query.SysUserQuery;
import com.smart.campus.enums.ResponseCodeEnum;
import com.smart.campus.exception.BusinessException;
import com.smart.campus.service.ClassInfoService;
import com.smart.campus.service.StudentService;
import com.smart.campus.service.SysUserService;
import com.smart.campus.utils.PasswordUtils;
import com.smart.campus.web.entity.dto.StudentLoginDTO;
import com.smart.campus.web.entity.vo.StudentLoginVO;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import jakarta.annotation.Resource;
import java.time.Duration;
import java.util.List;
import java.util.UUID;

/**
 * 学生登录业务编排
 * 账号支持手机号或学号，密码使用统一 SHA-256 校验；
 * 登录成功后生成 token 写入 Redis，请求头 studentToken 携带。
 */
@Service
public class StudentLoginWebBiz {

    /**
     * 角色类型：学生
     */
    private static final Integer ROLE_STUDENT = 3;

    /**
     * Redis 登录 token 前缀
     */
    private static final String LOGIN_TOKEN_PREFIX = "smart-campus:student:token:";

    /**
     * 登录有效期：7 天
     */
    private static final Duration LOGIN_EXPIRE = Duration.ofDays(7);

    @Resource
    private SysUserService sysUserService;

    @Resource
    private StudentService studentService;

    @Resource
    private ClassInfoService classInfoService;

    @Resource
    private StringRedisTemplate stringRedisTemplate;

    /**
     * 学生登录：手机号 / 学号 + 密码
     */
    public StudentLoginVO login(StudentLoginDTO dto) throws BusinessException {
        if (!StringUtils.hasText(dto.getAccount()) || !StringUtils.hasText(dto.getPassword())) {
            throw new BusinessException(ResponseCodeEnum.CODE_600.getCode(), "请输入手机号或学号及密码");
        }
        SysUser user = findByPhone(dto.getAccount());
        if (user == null) {
            user = findByStudentNo(dto.getAccount());
        }
        if (user == null) {
            throw new BusinessException(ResponseCodeEnum.CODE_600.getCode(), "手机号 / 学号或密码错误");
        }
        if (!ROLE_STUDENT.equals(user.getRoleType())) {
            throw new BusinessException(ResponseCodeEnum.CODE_600.getCode(), "该账号不是学生账号");
        }
        if (user.getStatus() == null || user.getStatus() != 1) {
            throw new BusinessException(ResponseCodeEnum.CODE_600.getCode(), "账号已被停用，请联系管理员");
        }
        if (!PasswordUtils.encrypt(dto.getPassword()).equals(user.getPassword())) {
            throw new BusinessException(ResponseCodeEnum.CODE_600.getCode(), "手机号 / 学号或密码错误");
        }

        String token = UUID.randomUUID().toString().replace("-", "");
        stringRedisTemplate.opsForValue().set(LOGIN_TOKEN_PREFIX + token, String.valueOf(user.getUserId()), LOGIN_EXPIRE);

        Student student = studentService.getByUserId(user.getUserId());
        StudentLoginVO vo = new StudentLoginVO();
        vo.setToken(token);
        vo.setUserId(user.getUserId());
        vo.setRealName(user.getRealName());
        vo.setPhone(user.getPhone());
        vo.setGender(user.getGender());
        vo.setAvatar(user.getAvatar());
        if (student != null) {
            vo.setStudentNo(student.getStudentNo());
            if (student.getClassId() != null) {
                ClassInfoQuery classQuery = new ClassInfoQuery();
                classQuery.setClassId(student.getClassId());
                List<ClassInfo> classes = classInfoService.findListByParam(classQuery);
                if (!classes.isEmpty()) {
                    vo.setClassName(classes.get(0).getClassName());
                }
            }
        }
        return vo;
    }

    /**
     * 退出登录：清除 token
     */
    public void logout(String token) {
        if (StringUtils.hasText(token)) {
            stringRedisTemplate.delete(LOGIN_TOKEN_PREFIX + token);
        }
    }

    private SysUser findByPhone(String account) {
        SysUserQuery query = new SysUserQuery();
        query.setPhone(account);
        query.setRoleType(ROLE_STUDENT);
        List<SysUser> users = sysUserService.findListByParam(query);
        return users.isEmpty() ? null : users.get(0);
    }

    private SysUser findByStudentNo(String account) {
        Student student = studentService.getByStudentNo(account);
        return student == null ? null : sysUserService.getByUserId(student.getUserId());
    }
}
