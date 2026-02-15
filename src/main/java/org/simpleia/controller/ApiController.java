package org.simpleia.controller;

import lombok.extern.slf4j.Slf4j;
import org.simpleia.dto.QuestionDto;
import org.simpleia.service.QuestionService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
public class ApiController {

    private final QuestionService questionService;

    public ApiController(QuestionService questionService) {
        this.questionService = questionService;
    }

    @PostMapping("/api/question")
    public long question(@RequestBody QuestionDto questionDto) {
        log.info("nouvelle question : {}", questionDto);
        var res = questionService.nouvelleQuestion(questionDto);
        log.info("id de la question : {}", res);
        return res;
    }

}
