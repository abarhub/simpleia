package org.simpleia.controller;

import lombok.extern.slf4j.Slf4j;
import org.simpleia.dto.QuestionDto;
import org.simpleia.dto.ReponseDto;
import org.simpleia.service.QuestionService;
import org.springframework.web.bind.annotation.*;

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

    @GetMapping("/api/tacheTermine")
    public boolean isTacheTerminee(@RequestParam long id) {
        log.info("isTacheTerminee {}", id);
        var res = questionService.tacheTerminee(id);
        log.info("isTacheTerminee {} : {}", id, res);
        return res;
    }

    @GetMapping("/api/reponse")
    public ReponseDto getReponse(@RequestParam long id) {
        log.info("getReponse {}", id);
        var res = questionService.getReponse(id);
        log.info("getReponse {} : {}", id, res);
        return res;
    }

}
