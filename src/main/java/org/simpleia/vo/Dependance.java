package org.simpleia.vo;

public class Dependance {

    private String groupId;
    private String artifactId;
    private String version;

    public String getGroupId() {
        return groupId;
    }

    public void setGroupId(String groupId) {
        this.groupId = groupId;
    }

    public String getArtifactId() {
        return artifactId;
    }

    public void setArtifactId(String artifactId) {
        this.artifactId = artifactId;
    }

    public String getVersion() {
        return version;
    }

    public Dependance setVersion(String version) {
        this.version = version;
        return this;
    }

    @Override
    public String toString() {
        return groupId + ':' + artifactId + ':' + version;
    }
}
