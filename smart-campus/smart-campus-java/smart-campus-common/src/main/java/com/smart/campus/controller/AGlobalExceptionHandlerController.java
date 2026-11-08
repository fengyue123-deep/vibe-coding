package com.smart.campus.controller;

import com.smart.campus.entity.vo.ResponseVo;
import com.smart.campus.enums.ResponseCodeEnum;
import com.smart.campus.exception.BusinessException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.NoHandlerFoundException;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.validation.BindException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.dao.DuplicateKeyException;

@RestControllerAdvice
public class AGlobalExceptionHandlerController extends ABaseController{
    private static final Logger logger = LoggerFactory.getLogger(AGlobalExceptionHandlerController.class);
    @ExceptionHandler(value = Exception.class)
    Object handleException(Exception e, HttpServletRequest request){
        logger.error("请求错误,请求地址{},错误信息:",request.getRequestURI(),e);
        ResponseVo ajaxResponse = new ResponseVo();
        //404
        if(e instanceof NoHandlerFoundException){
            ajaxResponse.setCode(ResponseCodeEnum.CODE_404.getCode());
            ajaxResponse.setInfo(ResponseCodeEnum.CODE_404.getMsg());
            ajaxResponse.setStatus(STATUC_ERROR);
        }else if(e instanceof BusinessException){
            //业务错误
            BusinessException biz = (BusinessException) e;
            ajaxResponse.setCode(biz.getCode());
            ajaxResponse.setInfo(biz.getMessage());
            ajaxResponse.setStatus(STATUC_ERROR);
         }else if(e instanceof MethodArgumentNotValidException){
            //请求体校验失败：返回字段上的提示信息
            MethodArgumentNotValidException validException = (MethodArgumentNotValidException) e;
            String message = validException.getBindingResult().getFieldErrors().isEmpty()
                    ? ResponseCodeEnum.CODE_600.getMsg()
                    : validException.getBindingResult().getFieldErrors().get(0).getDefaultMessage();
            ajaxResponse.setCode(ResponseCodeEnum.CODE_600.getCode());
            ajaxResponse.setInfo(message);
            ajaxResponse.setStatus(STATUC_ERROR);
        }else if(e instanceof BindException){
            //参数类型错误
            ajaxResponse.setCode(ResponseCodeEnum.CODE_600.getCode());
            ajaxResponse.setInfo(ResponseCodeEnum.CODE_600.getMsg());
            ajaxResponse.setStatus(STATUC_ERROR);
        }else if(e instanceof DuplicateKeyException){
            //主键冲突
            ajaxResponse.setCode(ResponseCodeEnum.CODE_601.getCode());
            ajaxResponse.setInfo(ResponseCodeEnum.CODE_601.getMsg());
            ajaxResponse.setStatus(STATUC_ERROR);
        }else{
            ajaxResponse.setCode(ResponseCodeEnum.CODE_500.getCode());
            ajaxResponse.setInfo(ResponseCodeEnum.CODE_500.getMsg());
            ajaxResponse.setStatus(STATUC_ERROR);
        }
        return ajaxResponse;
    }
}
