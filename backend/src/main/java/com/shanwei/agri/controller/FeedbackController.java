package com.shanwei.agri.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.shanwei.agri.common.RequireRole;
import com.shanwei.agri.common.Result;
import com.shanwei.agri.common.UserContext;
import com.shanwei.agri.dto.Requests;
import com.shanwei.agri.entity.Feedback;
import com.shanwei.agri.mapper.FeedbackMapper;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/feedback")
@RequiredArgsConstructor
@RequireRole("CONSUMER")
public class FeedbackController {

    private final FeedbackMapper feedbackMapper;

    @PostMapping
    public Result<Feedback> create(@Valid @RequestBody Requests.FeedbackForm req) {
        Feedback feedback = new Feedback();
        feedback.setUserId(UserContext.userId());
        feedback.setContent(req.getContent().trim());
        feedback.setContact(req.getContact());
        feedback.setStatus("PENDING");
        feedback.setCreatedAt(LocalDateTime.now());
        feedbackMapper.insert(feedback);
        return Result.ok(feedback);
    }

    @GetMapping("/my")
    public Result<List<Feedback>> my() {
        return Result.ok(feedbackMapper.selectList(new QueryWrapper<Feedback>()
                .eq("user_id", UserContext.userId()).orderByDesc("created_at")));
    }
}
