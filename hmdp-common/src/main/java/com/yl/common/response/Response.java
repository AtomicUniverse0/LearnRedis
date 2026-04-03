package com.yl.common.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Response<T> implements Serializable {
    @Serial
    private static final long serialVersionUID = -7417587106296621979L;

    private Boolean success;
    private String errorMsg;
    private T data;
    private Long total;

    public static <T> Response<T> ok(){
        return new Response<T>(true, null, null, null);
    }

    public static <T> Response<T> ok(T data){
        return new Response<T>(true, null, data, null);
    }

    public static <T extends List<?>> Response<T> ok(T data, Long total){
        return new Response<T>(true, null, data, total);
    }

    public static <T> Response<T> fail(String errorMsg){
        return new Response<T>(false, errorMsg, null, null);
    }
}
