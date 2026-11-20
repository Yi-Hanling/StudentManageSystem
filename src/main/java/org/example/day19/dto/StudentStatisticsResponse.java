package org.example.day19.dto;

import java.util.List;

public class StudentStatisticsResponse {
    private long total;
    private List<DeptCount> deptCounts;

    public StudentStatisticsResponse(long total,List<DeptCount> deptCounts){
        this.total=total;
        this.deptCounts=deptCounts;
    }
    public void setTotal(long total){
        this.total=total;
    }
    public void setDeptCounts(List<DeptCount> deptCounts){
        this.deptCounts=deptCounts;
    }
    public long getTotal(){
        return total;
    }
    public List<DeptCount> getDeptCounts(){
        return deptCounts;
    }

    public static class DeptCount{
        private String dept;
        private long count;

        public DeptCount(String dept,long count){
            this.dept=dept;
            this.count=count;
        }

        public void setDept(String dept){
            this.dept=dept;
        }
        public void setCount(long count){
            this.count=count;
        }
        public String getDept(){
            return dept;
        }
        public long getCount(){
            return count;
        }
    }
}
