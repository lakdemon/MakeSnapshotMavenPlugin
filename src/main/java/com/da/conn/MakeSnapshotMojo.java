package com.da.conn;

import org.apache.maven.plugin.AbstractMojo;
import org.apache.maven.plugin.MojoExecutionException;
import org.apache.maven.plugins.annotations.Component;
import org.apache.maven.plugins.annotations.Mojo;
import org.apache.maven.project.MavenProject;
import org.dom4j.*;
import org.dom4j.io.SAXReader;
import org.dom4j.io.XMLWriter;

import java.io.FileOutputStream;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Mojo(name = "makeSnapshot")
public class MakeSnapshotMojo extends AbstractMojo
{
    @Component
    protected MavenProject mavenProject;

    public void execute() throws MojoExecutionException {

        Path pomFile = Paths.get(mavenProject.getFile().getPath());
        String currentVersion = mavenProject.getVersion();
        getLog().info("###################################################################");
        getLog().info("Root Pom detected: "+ pomFile.toString());
        getLog().info("Current verion:" + currentVersion);
        getLog().info("###################################################################");

        SAXReader xmlReader = new SAXReader();
        try {
            Map<String, String> nsContext = new HashMap<>();
            nsContext.put("p", "http://maven.apache.org/POM/4.0.0");
            DocumentFactory.getInstance().setXPathNamespaceURIs(nsContext);
            Document input = xmlReader.read(mavenProject.getFile());
            Node node = input.selectSingleNode("//p:project/p:version");
            if(!node.getText().endsWith("-SNAPSHOT")) {
                node.setText(node.getText()+"-SNAPSHOT");
            }
            FileOutputStream oldFile = new FileOutputStream(mavenProject.getFile().toString());
            XMLWriter writer = new XMLWriter(oldFile);
            writer.write(input);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
