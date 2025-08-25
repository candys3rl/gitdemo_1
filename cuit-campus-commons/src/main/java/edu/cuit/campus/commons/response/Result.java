package edu.cuit.campus.commons.response;

public record Result<T>(ServiceStatus status, T data, String message, Integer code) {

    public static Result ok(){
        return new Result(ServiceStatus.SUCCESS, null, null, 200);
    }

    public static<T> Result ok(T data){
        return new Result(ServiceStatus.SUCCESS, data, null, 200);
    }

    public static<T> Result ok(T data, String message){
        return new Result(ServiceStatus.SUCCESS, data, message, 200);
    }

    public static Result fail(){
        return new Result(ServiceStatus.FAIL, null, null, 400);
    }

    public static Result fail(String message){
        return new Result(ServiceStatus.FAIL, null, message, 400);
    }

    // 新增方法：支持自定义状态码
    public Result<T> code(Integer code) {
        return new Result<>(this.status, this.data, this.message, code);
    }

    public Result<T> message(String message) {
        return new Result<>(this.status, this.data, message, this.code);
    }
}