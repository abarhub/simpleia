package org.simpleia.controller;

import org.simpleia.properties.ChatProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Controller
public class IndexController {

    private static final Logger LOGGER = LoggerFactory.getLogger(IndexController.class);

    private final ChatProperties chatProperties;

    public IndexController(ChatProperties chatProperties) {
        this.chatProperties = chatProperties;
    }

    @GetMapping("")
    public String showUserList(Model model) {

        Map<String, List<String>> mapPaysVilles;

        mapPaysVilles=chatProperties.getListeProviders();

        model.addAttribute("mapPaysVilles", mapPaysVilles);

        LOGGER.info("Index page: {}", mapPaysVilles);

        return "index";
    }

}
