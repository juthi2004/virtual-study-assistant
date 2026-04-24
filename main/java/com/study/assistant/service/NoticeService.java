package com.study.assistant.service;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.study.assistant.entity.Notice;
import com.study.assistant.repository.NoticeRepository;


@Service
public class NoticeService {

    @Autowired
    private NoticeRepository noticeRepository;

    public Notice saveNotice(Notice notice){
        return noticeRepository.save(notice);
    }
    public List<Notice> getAllNotices() {
    return noticeRepository.findAll();
}
public List<Notice> getByBatch(String batch) {
    return noticeRepository.findByBatch(batch);
}

    public void deleteNotice(Long id) {
    noticeRepository.deleteById(id);
}
}