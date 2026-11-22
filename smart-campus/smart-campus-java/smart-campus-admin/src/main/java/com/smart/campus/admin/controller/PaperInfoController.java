package com.smart.campus.admin.controller;

import com.smart.campus.admin.annotation.RequiresPermission;
import com.smart.campus.admin.biz.PaperInfoAdminBiz;
import com.smart.campus.admin.entity.dto.PaperSaveDTO;
import com.smart.campus.admin.entity.dto.PaperStatusDTO;
import com.smart.campus.admin.entity.vo.PaperInfoVO;
import com.smart.campus.controller.ABaseController;
import com.smart.campus.entity.query.PaperInfoQuery;
import com.smart.campus.entity.vo.PaginationResultVo;
import com.smart.campus.entity.vo.ResponseVo;
import com.smart.campus.exception.BusinessException;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 试卷管理接口
 * 模块前缀 paperInfo，动作遵循项目通用动词（loadDataList / add / update / delete / detail）。
 */
@RestController
@RequiresPermission("teachPaper")
@RequestMapping("/paperInfo")
@Validated
public class PaperInfoController extends ABaseController {

    @Resource
    private PaperInfoAdminBiz paperInfoAdminBiz;

    /**
     * 分页查询试卷列表
     */
    @PostMapping("loadDataList")
    public ResponseVo<PaginationResultVo<PaperInfoVO>> loadDataList(@RequestBody PaperInfoQuery query) {
        return getSuccessResponseVo(paperInfoAdminBiz.loadDataList(query));
    }

    /**
     * 新增试卷
     */
    @PostMapping("add")
    public ResponseVo<Void> add(@RequestBody @Valid PaperSaveDTO bean) throws BusinessException {
        paperInfoAdminBiz.add(bean);
        return getSuccessResponseVo(null);
    }

    /**
     * 修改试卷
     */
    @PostMapping("update")
    public ResponseVo<Void> update(@RequestBody @Valid PaperSaveDTO bean) throws BusinessException {
        paperInfoAdminBiz.update(bean);
        return getSuccessResponseVo(null);
    }

    /**
     * 删除试卷
     */
    @PostMapping("delete")
    public ResponseVo<Void> delete(@RequestBody PaperSaveDTO bean) throws BusinessException {
        paperInfoAdminBiz.delete(bean.getPaperId());
        return getSuccessResponseVo(null);
    }

    /**
     * 修改试卷状态（列表内启用 / 禁用）
     */
    @PostMapping("updateStatus")
    public ResponseVo<Void> updateStatus(@RequestBody @Valid PaperStatusDTO bean) throws BusinessException {
        paperInfoAdminBiz.updateStatus(bean);
        return getSuccessResponseVo(null);
    }

    /**
     * 试卷详情（含分组题目与选项）
     */
    @PostMapping("detail")
    public ResponseVo<PaperInfoVO> detail(@RequestBody PaperSaveDTO bean) throws BusinessException {
        return getSuccessResponseVo(paperInfoAdminBiz.detail(bean.getPaperId()));
    }
}
