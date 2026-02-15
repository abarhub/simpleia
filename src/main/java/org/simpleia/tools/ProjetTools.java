package org.simpleia.tools;


import com.fasterxml.jackson.databind.ObjectMapper;
import org.simpleia.meteo.properties.AppProperties;
import org.simpleia.projet.service.RechercheRepertoireService;
import org.simpleia.service.RunService;
import org.simpleia.vo.Dependance;
import org.simpleia.projet.vo.Projet;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestClient;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Path;
import java.util.*;

@Service
public class ProjetTools {

    private static final Logger LOGGER = LoggerFactory.getLogger(ProjetTools.class);

    private final RunService runService;

    private List<Projet> listeProjets = List.of();

    private final Map<String, String> mapDependances = new HashMap<>();

    private final RechercheRepertoireService rechercheRepertoireService;

    private final AppProperties appProperties;

    public ProjetTools(RunService runService, RechercheRepertoireService rechercheRepertoireService, AppProperties appProperties) {
        this.runService = runService;
        this.rechercheRepertoireService = rechercheRepertoireService;
        this.appProperties = appProperties;
    }

    @Tool(description = "Retourne la liste des projets disponibles")
    public List<String> getListeProjets() {
        LOGGER.info("getListeProjets");
        listeProjets = calculListeProjets();
        return listeProjets.stream().map(Projet::getNom).toList();
    }

    private List<Projet> calculListeProjets() {
        var liste = appProperties.getRepertoireProjets();
        var repertoireExclusions = appProperties.getRepertoireExclusions();
        if (CollectionUtils.isEmpty(liste)) {
            return List.of();
        } else {
            List<Projet> liste2 = new ArrayList<>();
            for (var p : liste) {
                try {
                    var res = rechercheRepertoireService.findPomFiles(Path.of(p), new HashSet<>(repertoireExclusions));
                    liste2.addAll(res);
                } catch (IOException e) {
                    LOGGER.error("error", e);
                }
            }
            return liste2;
        }
    }

    @Tool(description = "Retourne les dépendances exacte d'un projet")
    public List<Dependance> getProjetDependances(String nomProjet) {
        List<Dependance> res = List.of();
        LOGGER.info("getProjetDependances {}", nomProjet);
        if (nomProjet != null && listeProjets.contains(nomProjet)) {
            res = getDependances(nomProjet);
        }
        LOGGER.info("res {}", res);
        return res;
    }

    private List<Dependance> getDependances(String nomProjet) {
        List<Dependance> res = new ArrayList<>();
        try {
            String repertoire = ".";
            String cheminPom = repertoire + "/pom.xml";
            LOGGER.info("chemin pom: '{}'", cheminPom);
            int res2 = runService.runCommand(x -> LOGGER.info("exec {}", x),
                    "cmd", "/C", "mvn", "-f", cheminPom,//"-f " + cheminPom,
                    "dependency:tree", "-DoutputType=json",
                    "-DoutputFile=" + "target/dependency-tree.json");
            LOGGER.info("exit code : {}", res2);
            if (res2 == 0) {
                ObjectMapper mapper = new ObjectMapper();
                try (InputStream is = new FileInputStream("target/dependency-tree.json")) {
                    var res3 = mapper.readTree(is);
                    LOGGER.info("res {}", res3);
                    if (res3 != null) {
                        if (res3.isObject() && res3.has("children")) {
                            var res4 = res3.get("children");
                            if (res4 != null && res4.isArray() && !res4.isEmpty()) {
                                for (int i = 0; i < res4.size(); i++) {
                                    var res5 = res4.get(i);
                                    if (res5 != null && res5.isObject()) {
                                        var groupId = "";
                                        var artifactId = "";
                                        var version = "";
                                        if (res5.has("groupId")) {
                                            groupId = res5.get("groupId").asText();
                                        }
                                        if (res5.has("artifactId")) {
                                            artifactId = res5.get("artifactId").asText();
                                        }
                                        if (res5.has("version")) {
                                            version = res5.get("version").asText();
                                        }
                                        Dependance dep = new Dependance();
                                        dep.setGroupId(groupId);
                                        dep.setArtifactId(artifactId);
                                        dep.setVersion(version);
                                        res.add(dep);
                                    }
                                    LOGGER.info("res5 {}", res5);
                                }
                            }
                        }
                    }


                }
            }
        } catch (Exception e) {
            LOGGER.error("error", e);
        }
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
                version = getVersion(groupId, artifactId);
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

    private String getVersion(String groupId, String artifactId) {
        //String url = "https://search.maven.org/solrsearch/select?q=g:" + groupId + "+AND+a:" + artifactId + "&rows=1&wt=json&core=gav";
        String url = "https://api.deps.dev/v3/systems/maven/packages/" + groupId + ":" + artifactId;
        LOGGER.info("url {}", url);
        try {
            var restClient = RestClient.create();
            String result = restClient.get()
                    .uri(url)
                    .retrieve()
                    .body(String.class);
            LOGGER.info("result {}", result);
            if (StringUtils.hasText(result)) {
                ObjectMapper mapper = new ObjectMapper();
                try {
                    var res3 = mapper.readTree(result);
                    if (res3 != null && res3.has("versions")) {
                        var response = res3.get("versions");
                        if (response != null && response.isArray()) {
                            for (int i = 0; i < response.size(); i++) {
                                var item = response.get(i);
                                if (item.has("isDefault") && item.get("isDefault").asBoolean()) {
                                    if (item.has("versionKey")) {
                                        var versionKey = item.get("versionKey");
                                        if (versionKey.has("version")) {
                                            return versionKey.get("version").asText();
                                        }
                                    }
                                    break;
                                }
                            }
                        }

                    }
                } catch (Exception e) {
                    LOGGER.error("error", e);
                }
            }
        } catch (Exception e) {
            LOGGER.error("error", e);
        }
        return "";
    }

}
