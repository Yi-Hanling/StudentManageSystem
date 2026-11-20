package org.example.day19.dto;

import org.example.day19.entity.Student;

public class StudentResponse {
    private String snum;
    private String sname;
    private String sex;
    private String dept;
    private String birthday;
    private String telephone;

    public StudentResponse(){};

    public StudentResponse(String snum,String sname,String sex,String dept,String birthday,String telephone){
        this.snum=snum;
        this.sname=sname;
        this.sex=sex;
        this.dept=dept;
        this.birthday=birthday;
        this.telephone=telephone;
    }

    public static StudentResponse from(Student student){
        return new StudentResponse(
                student.getSnum(),
                student.getSname(),
                student.getSex(),
                student.getDept(),
                student.getBirthday(),
                student.getTelephone()
        );
    }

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
