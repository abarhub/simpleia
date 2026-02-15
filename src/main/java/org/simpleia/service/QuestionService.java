package org.simpleia.service;

import lombok.extern.slf4j.Slf4j;
import org.simpleia.dto.QuestionDto;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicLong;

@Slf4j
@Service
public class QuestionService {

    private final ExecutorService executorService = Executors.newCachedThreadPool();

    private final Map<Long, Future<String>> map = new ConcurrentHashMap<>();

    private final AtomicLong atomicLong = new AtomicLong(1);

    private final IAService iaService;

    public QuestionService(IAService iaService) {
        this.iaService = iaService;
    }

    public long nouvelleQuestion(QuestionDto questionDto) {
        if(questionDto!=null&& StringUtils.hasText(questionDto.getMessage())) {
            Future<String> futur = executorService.submit(() -> executeRequete(questionDto));
            long id = atomicLong.getAndIncrement();
            map.put(id, futur);
            return id;
        } else {
            return -1;
        }
    }

    private String executeRequete(QuestionDto questionDto) {
        try {
            return iaService.executeRequete(questionDto.getMessage());
        } catch (Exception e) {
            log.error("erreur lors de l'appel à l'IA", e);
            return null;
        }
    }

}
