package com.couple.website.controller;

import com.couple.website.entity.Interaction;
import com.couple.website.repository.InteractionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Random;

@RestController
@RequestMapping("/api/interactions")
@CrossOrigin(origins = "*")
public class InteractionController {

    @Autowired
    private InteractionRepository interactionRepository;

    private static final String[] RANDOM_QUESTIONS = {
        "今天最开心的事情是什么？",
        "如果可以回到过去，你最想改变什么？",
        "你觉得我们之间最特别的地方是什么？",
        "描述一下你理想中的约会",
        "你最喜欢我的哪个特质？",
        "如果我们一起去旅行，你最想去哪里？",
        "你觉得什么时候的我最可爱？",
        "分享一个关于我们的美好回忆",
        "你希望我们的未来是什么样子的？",
        "如果用一种颜色形容我们的感情，你会选择什么？",
        "你最想和我一起做的事情是什么？",
        "描述一下你心目中完美的一天",
        "你觉得我们第一次见面时的感觉如何？",
        "如果可以给过去的自己一个建议，你会说什么？",
        "你最感谢我为你做的哪件事？"
    };

    /**
     * 获取所有互动记录
     * @param page 页码
     * @param size 每页大小
     * @param type 互动类型筛选
     * @return 互动记录列表
     */
    @GetMapping
    public ResponseEntity<Map<String, Object>> getAllInteractions(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String type) {

        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<Interaction> interactionPage;

        if (type != null) {
            interactionPage = interactionRepository.findByType(
                Interaction.InteractionType.valueOf(type.toUpperCase()),
                pageable
            );
        } else {
            interactionPage = interactionRepository.findAllByOrderByCreatedAtDesc(pageable);
        }

        return ResponseEntity.ok(Map.of(
            "success", true,
            "interactions", interactionPage.getContent().stream().map(this::convertToMap).toList(),
            "pagination", Map.of(
                "currentPage", page,
                "totalPages", interactionPage.getTotalPages(),
                "totalElements", interactionPage.getTotalElements(),
                "size", size
            )
        ));
    }

    /**
     * 获取当前用户的互动记录
     * @param page 页码
     * @param size 每页大小
     * @param type 互动类型筛选
     * @param request HTTP请求
     * @return 用户互动记录列表
     */
    @GetMapping("/my")
    public ResponseEntity<Map<String, Object>> getMyInteractions(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String type,
            HttpServletRequest request) {

        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) {
            return ResponseEntity.unauthorized().body(Map.of(
                "success", false,
                "message", "用户未认证"
            ));
        }

        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<Interaction> interactionPage;

        if (type != null) {
            interactionPage = interactionRepository.findByUserIdAndType(
                userId,
                Interaction.InteractionType.valueOf(type.toUpperCase()),
                pageable
            );
        } else {
            interactionPage = interactionRepository.findByUserId(userId, pageable);
        }

        return ResponseEntity.ok(Map.of(
            "success", true,
            "interactions", interactionPage.getContent().stream().map(this::convertToMap).toList(),
            "pagination", Map.of(
                "currentPage", page,
                "totalPages", interactionPage.getTotalPages(),
                "totalElements", interactionPage.getTotalElements(),
                "size", size
            )
        ));
    }

    /**
     * 每日签到
     * @param request HTTP请求
     * @return 签到结果
     */
    @PostMapping("/checkin")
    public ResponseEntity<Map<String, Object>> dailyCheckin(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) {
            return ResponseEntity.unauthorized().body(Map.of(
                "success", false,
                "message", "用户未认证"
            ));
        }

        // 检查今天是否已经签到
        boolean hasCheckedInToday = interactionRepository.hasCheckedInToday(userId, LocalDate.now());
        if (hasCheckedInToday) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "message", "今天已经签到过了"
            ));
        }

        // 获取连续签到天数
        int consecutiveDays = interactionRepository.getConsecutiveCheckinDays(userId);

        // 计算签到积分（连续签到有额外奖励）
        int points = 10; // 基础积分
        if (consecutiveDays >= 7) {
            points += 5; // 连续7天额外奖励
        }
        if (consecutiveDays >= 30) {
            points += 10; // 连续30天额外奖励
        }

        // 创建签到记录
        Interaction checkin = new Interaction();
        checkin.setUserId(userId);
        checkin.setType(Interaction.InteractionType.CHECKIN);
        checkin.setContent("每日签到");
        checkin.setPoints(points);
        checkin.setCreatedAt(LocalDateTime.now());

        Interaction savedCheckin = interactionRepository.save(checkin);

        // 获取总积分
        int totalPoints = interactionRepository.getTotalPointsByUserId(userId);

        return ResponseEntity.ok(Map.of(
            "success", true,
            "message", "签到成功",
            "checkin", convertToMap(savedCheckin),
            "consecutiveDays", consecutiveDays + 1,
            "pointsEarned", points,
            "totalPoints", totalPoints
        ));
    }

    /**
     * 获取签到状态
     * @param request HTTP请求
     * @return 签到状态信息
     */
    @GetMapping("/checkin/status")
    public ResponseEntity<Map<String, Object>> getCheckinStatus(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) {
            return ResponseEntity.unauthorized().body(Map.of(
                "success", false,
                "message", "用户未认证"
            ));
        }

        boolean hasCheckedInToday = interactionRepository.hasCheckedInToday(userId, LocalDate.now());
        int consecutiveDays = interactionRepository.getConsecutiveCheckinDays(userId);
        int totalPoints = interactionRepository.getTotalPointsByUserId(userId);
        int monthlyCheckins = interactionRepository.getMonthlyCheckinCount(userId, LocalDate.now());

        return ResponseEntity.ok(Map.of(
            "success", true,
            "hasCheckedInToday", hasCheckedInToday,
            "consecutiveDays", consecutiveDays,
            "totalPoints", totalPoints,
            "monthlyCheckins", monthlyCheckins
        ));
    }

    /**
     * 获取随机提问
     * @param request HTTP请求
     * @return 随机问题
     */
    @GetMapping("/question/random")
    public ResponseEntity<Map<String, Object>> getRandomQuestion(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) {
            return ResponseEntity.unauthorized().body(Map.of(
                "success", false,
                "message", "用户未认证"
            ));
        }

        Random random = new Random();
        String question = RANDOM_QUESTIONS[random.nextInt(RANDOM_QUESTIONS.length)];

        return ResponseEntity.ok(Map.of(
            "success", true,
            "question", question
        ));
    }

    /**
     * 回答问题
     * @param answerRequest 回答请求
     * @param request HTTP请求
     * @return 回答结果
     */
    @PostMapping("/question/answer")
    public ResponseEntity<Map<String, Object>> answerQuestion(
            @RequestBody AnswerQuestionRequest answerRequest,
            HttpServletRequest request) {

        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) {
            return ResponseEntity.unauthorized().body(Map.of(
                "success", false,
                "message", "用户未认证"
            ));
        }

        // 创建问答记录
        Interaction questionAnswer = new Interaction();
        questionAnswer.setUserId(userId);
        questionAnswer.setType(Interaction.InteractionType.QUESTION);
        questionAnswer.setContent(answerRequest.getQuestion());
        questionAnswer.setResponse(answerRequest.getAnswer());
        questionAnswer.setPoints(5); // 回答问题获得5积分
        questionAnswer.setCreatedAt(LocalDateTime.now());

        Interaction savedAnswer = interactionRepository.save(questionAnswer);

        return ResponseEntity.ok(Map.of(
            "success", true,
            "message", "回答已保存",
            "answer", convertToMap(savedAnswer)
        ));
    }

    /**
     * 发送电子情书
     * @param letterRequest 情书请求
     * @param request HTTP请求
     * @return 发送结果
     */
    @PostMapping("/letter")
    public ResponseEntity<Map<String, Object>> sendLoveLetter(
            @RequestBody SendLetterRequest letterRequest,
            HttpServletRequest request) {

        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) {
            return ResponseEntity.unauthorized().body(Map.of(
                "success", false,
                "message", "用户未认证"
            ));
        }

        // 创建情书记录
        Interaction letter = new Interaction();
        letter.setUserId(userId);
        letter.setType(Interaction.InteractionType.LETTER);
        letter.setContent(letterRequest.getTitle());
        letter.setResponse(letterRequest.getContent());
        letter.setPoints(15); // 写情书获得15积分
        letter.setCreatedAt(LocalDateTime.now());

        Interaction savedLetter = interactionRepository.save(letter);

        return ResponseEntity.ok(Map.of(
            "success", true,
            "message", "情书发送成功",
            "letter", convertToMap(savedLetter)
        ));
    }

    /**
     * 获取所有情书
     * @param page 页码
     * @param size 每页大小
     * @return 情书列表
     */
    @GetMapping("/letters")
    public ResponseEntity<Map<String, Object>> getAllLetters(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<Interaction> letterPage = interactionRepository.findByType(
            Interaction.InteractionType.LETTER,
            pageable
        );

        return ResponseEntity.ok(Map.of(
            "success", true,
            "letters", letterPage.getContent().stream().map(this::convertToMap).toList(),
            "pagination", Map.of(
                "currentPage", page,
                "totalPages", letterPage.getTotalPages(),
                "totalElements", letterPage.getTotalElements(),
                "size", size
            )
        ));
    }

    /**
     * 获取问答记录
     * @param page 页码
     * @param size 每页大小
     * @return 问答记录列表
     */
    @GetMapping("/questions")
    public ResponseEntity<Map<String, Object>> getAllQuestions(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<Interaction> questionPage = interactionRepository.findByType(
            Interaction.InteractionType.QUESTION,
            pageable
        );

        return ResponseEntity.ok(Map.of(
            "success", true,
            "questions", questionPage.getContent().stream().map(this::convertToMap).toList(),
            "pagination", Map.of(
                "currentPage", page,
                "totalPages", questionPage.getTotalPages(),
                "totalElements", questionPage.getTotalElements(),
                "size", size
            )
        ));
    }

    /**
     * 获取最近的互动记录
     * @param limit 限制数量
     * @param request HTTP请求
     * @return 最近的互动记录
     */
    @GetMapping("/recent")
    public ResponseEntity<Map<String, Object>> getRecentInteractions(
            @RequestParam(defaultValue = "10") int limit,
            HttpServletRequest request) {

        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) {
            return ResponseEntity.unauthorized().body(Map.of(
                "success", false,
                "message", "用户未认证"
            ));
        }

        List<Interaction> recentInteractions = interactionRepository.findRecentInteractionsByUserId(userId, limit);

        return ResponseEntity.ok(Map.of(
            "success", true,
            "interactions", recentInteractions.stream().map(this::convertToMap).toList()
        ));
    }

    /**
     * 获取互动统计信息
     * @param request HTTP请求
     * @return 统计信息
     */
    @GetMapping("/stats")
    public ResponseEntity<Map<String, Object>> getInteractionStats(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) {
            return ResponseEntity.unauthorized().body(Map.of(
                "success", false,
                "message", "用户未认证"
            ));
        }

        int totalPoints = interactionRepository.getTotalPointsByUserId(userId);
        int consecutiveDays = interactionRepository.getConsecutiveCheckinDays(userId);
        int monthlyCheckins = interactionRepository.getMonthlyCheckinCount(userId, LocalDate.now());

        long checkinCount = interactionRepository.countByUserIdAndType(userId, Interaction.InteractionType.CHECKIN);
        long questionCount = interactionRepository.countByUserIdAndType(userId, Interaction.InteractionType.QUESTION);
        long letterCount = interactionRepository.countByUserIdAndType(userId, Interaction.InteractionType.LETTER);

        return ResponseEntity.ok(Map.of(
            "success", true,
            "stats", Map.of(
                "totalPoints", totalPoints,
                "consecutiveDays", consecutiveDays,
                "monthlyCheckins", monthlyCheckins,
                "checkinCount", checkinCount,
                "questionCount", questionCount,
                "letterCount", letterCount
            )
        ));
    }

    /**
     * 根据ID获取互动记录详情
     * @param id 互动记录ID
     * @return 互动记录详情
     */
    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> getInteractionById(@PathVariable Long id) {
        Optional<Interaction> interactionOpt = interactionRepository.findById(id);

        if (interactionOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        Interaction interaction = interactionOpt.get();

        return ResponseEntity.ok(Map.of(
            "success", true,
            "interaction", convertToMap(interaction)
        ));
    }

    /**
     * 删除互动记录
     * @param id 互动记录ID
     * @param request HTTP请求
     * @return 删除结果
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> deleteInteraction(
            @PathVariable Long id,
            HttpServletRequest request) {

        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) {
            return ResponseEntity.unauthorized().body(Map.of(
                "success", false,
                "message", "用户未认证"
            ));
        }

        Optional<Interaction> interactionOpt = interactionRepository.findById(id);
        if (interactionOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        Interaction interaction = interactionOpt.get();

        // 检查权限（只能删除自己的互动记录）
        if (!interaction.getUserId().equals(userId)) {
            return ResponseEntity.status(403).body(Map.of(
                "success", false,
                "message", "无权限删除此互动记录"
            ));
        }

        interactionRepository.delete(interaction);

        return ResponseEntity.ok(Map.of(
            "success", true,
            "message", "互动记录删除成功"
        ));
    }

    /**
     * 将Interaction实体转换为Map
     * @param interaction 互动实体
     * @return Map格式的互动数据
     */
    private Map<String, Object> convertToMap(Interaction interaction) {
        return Map.of(
            "id", interaction.getId(),
            "userId", interaction.getUserId(),
            "type", interaction.getType().toString(),
            "content", interaction.getContent() != null ? interaction.getContent() : "",
            "response", interaction.getResponse() != null ? interaction.getResponse() : "",
            "points", interaction.getPoints(),
            "createdAt", interaction.getCreatedAt()
        );
    }

    // 内部类定义请求体结构
    public static class AnswerQuestionRequest {
        private String question;
        private String answer;

        // Getters and Setters
        public String getQuestion() { return question; }
        public void setQuestion(String question) { this.question = question; }
        public String getAnswer() { return answer; }
        public void setAnswer(String answer) { this.answer = answer; }
    }

    public static class SendLetterRequest {
        private String title;
        private String content;

        // Getters and Setters
        public String getTitle() { return title; }
        public void setTitle(String title) { this.title = title; }
        public String getContent() { return content; }
        public void setContent(String content) { this.content = content; }
    }
}