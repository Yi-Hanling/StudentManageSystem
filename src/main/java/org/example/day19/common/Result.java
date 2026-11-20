package org.example.day19.common;

public class Result<T> {
    private int code;
    private String message;
    private T data;

    public Result(int code,String message,T data){
        this.code=code;
        this.message=message;
        this.data=data;
    }
    public static <E>Result<E> success(E data){
        return new Result<>(200,"操作成功",data);
    }
    public static <E>Result<E> error(int code,String message){
        return new Result<>(code,message,null);
    }
    public int getCode(){
        return code;
    }
    public String getMessage(){
        return message;
    }
    public T getData(){
        return data;
    }
    public void setCode(int code){
        this.code=code;
    }
    public void setMessage(String message){
        this.message=message;
    }
    public void setData(T data){
        this.data=data;
    }
}
