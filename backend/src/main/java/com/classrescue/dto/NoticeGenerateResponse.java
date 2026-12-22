package com.classrescue.dto;

import com.classrescue.model.StudentNotice;

import java.util.List;

public class NoticeGenerateResponse {
    private List<StudentNotice> notices;
    private int count;

    public NoticeGenerateResponse(List<StudentNotice> notices) {
        this.notices = notices;
        this.count = notices != null ? notices.size() : 0;
    }

    public List<StudentNotice> getNotices() { return notices; }
    public int getCount() { return count; }
}
