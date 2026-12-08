package org.example.day19.dto;

import java.util.List;

public class StudentPageResponse {

    private List<StudentResponse> records;

    private int page;

    private int size;

    private long total;

    private long totalPages;

    public StudentPageResponse(){}

    public StudentPageResponse(
            List<StudentResponse> records,
            int page,
            int size,
            long total
    ) {
        this.records = records;
        this.page = page;
        this.size = size;
        this.total = total;
        this.totalPages = (total + size - 1) / size;
    }

    public List<StudentResponse> getRecords() {
        return records;
    }

    public int getPage() {
        return page;
    }

    public int getSize() {
        return size;
    }

    public long getTotal() {
        return total;
    }

    public long getTotalPages() {
        return totalPages;
    }
}