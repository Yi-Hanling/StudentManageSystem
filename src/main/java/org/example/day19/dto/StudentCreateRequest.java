package org.example.day19.dto;


import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class StudentCreateRequest {
    @NotBlank(message = "学号不能为空")
    private String snum;
    @NotBlank(message = "姓名不能为空")
    @Size(max = 30, message = "姓名长度不能超过30")
    private String sname;
    @NotBlank(message = "性别不能为空")
    @Pattern(regexp = "^[男女]$",message = "性别只能为男或女")
    private String sex;
    @NotBlank(message = "院系不能为空")
    private String dept;
    private String birthday;
    private String telephone;

    public StudentCreateRequest(){}

    public String getSnum(){
        return snum;
    }
    public String getSname(){
        return sname;
    }
    public String getSex(){
        return sex;
    }
    public String getDept(){
        return dept;
    }
    public String getBirthday(){
        return birthday;
    }
    public String getTelephone(){
        return telephone;
    }
    public void setSnum(String snum){
        this.snum=snum;
    }
    public void setSname(String sname){
        this.sname=sname;
    }
    public void setSex(String sex){
        this.sex=sex;
    }
    public void setDept(String dept){
        this.dept=dept;
    }
    public void setBirthday(String birthday){
        this.birthday=birthday;
    }
    public void setTelephone(String telephone){
        this.telephone=telephone;
    }
}
