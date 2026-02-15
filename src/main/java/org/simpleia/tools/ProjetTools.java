package org.simpleia.tools;


import org.simpleia.projet.service.ProjetService;
import org.simpleia.projet.vo.Projet;
import org.simpleia.vo.Dependance;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class ProjetTools {

    private static final Logger LOGGER = LoggerFactory.getLogger(ProjetTools.class);

    private final Map<String, String> mapDependances = new HashMap<>();

    private final ProjetService projetService;

    public ProjetTools(ProjetService projetService) {
        this.projetService = projetService;
    }

    @Tool(description = "Retourne la liste des projets disponibles")
    public List<String> getListeProjets() {
        LOGGER.info("getListeProjets");
        var listeProjets = projetService.getListeProjets();
        return listeProjets.stream().map(Projet::getNom).toList();
    }


    @Tool(description = "Retourne les dépendances exacte d'un projet")
    public List<Dependance> getProjetDependances(String nomProjet) {
        List<Dependance> res = List.of();
        LOGGER.info("getProjetDependances {}", nomProjet);
        if (nomProjet != null) {
            res = projetService.getDependances(nomProjet);
        }
        LOGGER.info("res {}", res);
        return res;
    }


    //    @Tool(description = "Retourne la derniere version d'une dependance")
    public String getDerniereDependance(String groupId, String artifactId) {
        LOGGER.info("getDerniereDependance {} {}", groupId, artifactId);
        var version = "";
        if (StringUtils.hasText(groupId) && StringUtils.hasText(artifactId)) {

            var couple = groupId + ":" + artifactId;
            if (mapDependances.containsKey(couple)) {
                LOGGER.info("récupération du cache");
                version = mapDependances.get(couple);
            } else {
                version = projetService.getVersion(groupId, artifactId);
                mapDependances.put(couple, version);
            }
        }
        LOGGER.info("getDerniereDependance version {} {} : {}", groupId, artifactId, version);
        return version;
    }

    @Tool(description = "Retourne la derniere version d'une liste de dependances")
    public List<Dependance> getDerniereDependance2(List<Dependance> liste) {
        return liste.stream()
                .map(x -> x.setVersion(getDerniereDependance(x.getGroupId(), x.getArtifactId())))
                .toList();
    }


}
