package com.smart.campus.controller;

import com.smart.campus.entity.vo.ResponseVo;
import com.smart.campus.enums.ResponseCodeEnum;
public class ABaseController {
    protected static final String STATUC_SUCCESS="success";
    protected static final String STATUC_ERROR="error";
    protected <T> ResponseVo getSuccessResponseVo(T t){
        ResponseVo<T> ResponseVo = new ResponseVo<>();
        ResponseVo.setStatus(STATUC_SUCCESS);
        ResponseVo.setCode(ResponseCodeEnum.CODE_200.getCode());
        ResponseVo.setInfo(ResponseCodeEnum.CODE_200.getMsg());
        ResponseVo.setData(t);
        return ResponseVo;
    }
}
