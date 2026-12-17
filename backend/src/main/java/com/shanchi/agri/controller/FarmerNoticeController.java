package com.shanchi.agri.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.shanchi.agri.common.BizException;
import com.shanchi.agri.common.RequireRole;
import com.shanchi.agri.common.Result;
import com.shanchi.agri.common.UserContext;
import com.shanchi.agri.dto.Requests;
import com.shanchi.agri.entity.Notice;
import com.shanchi.agri.mapper.NoticeMapper;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/farmer/notices")
@RequiredArgsConstructor
@RequireRole("FARMER")
public class FarmerNoticeController {

    private final NoticeMapper noticeMapper;

    @GetMapping
    public Result<List<Notice>> list() {
        return Result.ok(noticeMapper.selectList(new QueryWrapper<Notice>()
                .eq("farmer_id", UserContext.userId()).orderByDesc("created_at")));
    }

    @PostMapping
    public Result<Notice> create(@Valid @RequestBody Requests.NoticeForm req) {
        Notice notice = new Notice();
        notice.setFarmerId(UserContext.userId());
        notice.setTitle(req.getTitle().trim());
        notice.setContent(req.getContent().trim());
        notice.setCreatedAt(LocalDateTime.now());
        notice.setUpdatedAt(LocalDateTime.now());
        noticeMapper.insert(notice);
        return Result.ok(notice);
    }

    @PutMapping("/{id}")
    public Result<Notice> update(@PathVariable Long id, @Valid @RequestBody Requests.NoticeForm req) {
        Notice notice = getOwned(id);
        notice.setTitle(req.getTitle().trim());
        notice.setContent(req.getContent().trim());
        notice.setUpdatedAt(LocalDateTime.now());
        noticeMapper.updateById(notice);
        return Result.ok(noticeMapper.selectById(id));
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        noticeMapper.deleteById(getOwned(id).getId());
        return Result.ok();
    }

    private Notice getOwned(Long id) {
        Notice notice = noticeMapper.selectById(id);
        if (notice == null || !notice.getFarmerId().equals(UserContext.userId())) {
            throw new BizException(404, "公告不存在");
        }
        return notice;
    }
}
