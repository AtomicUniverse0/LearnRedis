package com.yl.common.exception;


import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

@Data
@ToString(callSuper = true)
@EqualsAndHashCode(callSuper = true)
public class HmdpException extends Exception {
    private String code;
    private String info;

    public HmdpException(String code){
        this.code = code;
    }

    public HmdpException(String code, String info){
        this.code = code;
        this.info = info;
    }

    public HmdpException(String code, Throwable cause){
        super(cause);
        this.code = code;
    }

    public  HmdpException(String code, String info, Throwable cause){
        super(cause);
        this.code = code;
        this.info = info;
    }
}
