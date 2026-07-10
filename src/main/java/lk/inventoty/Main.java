package lk.inventoty;

import org.apache.catalina.Context;
import org.apache.catalina.LifecycleException;
import org.apache.catalina.startup.Tomcat;
import org.glassfish.jersey.server.ResourceConfig;
import org.glassfish.jersey.servlet.ServletContainer;

import java.io.File;

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class Main {

    private static final int SERVER_PORT = 8080;
    private static final String CONTEXT_PATH = "/smart_supply_chain_system";
    public static void main(String[] args) {

        try {
            System.out.println("🔄 Starting Embedded Tomcat Server...");

            Tomcat tomcat = new Tomcat();
            tomcat.setPort(SERVER_PORT);
            tomcat.getConnector();


            File baseDir = new File(".");
            Context context = tomcat.addContext(CONTEXT_PATH, baseDir.getAbsolutePath());


            ResourceConfig resourceConfig = new ResourceConfig();


            resourceConfig.packages("lk.inventoty.config",
                    "lk.inventoty.dao", "lk.inventoty.entity", "lk.inventoty.controller");


            resourceConfig.register(org.glassfish.jersey.jackson.JacksonFeature.class);


            ServletContainer jerseyServletContainer = new ServletContainer(resourceConfig);
            Tomcat.addServlet(context, "JerseyServlet", jerseyServletContainer);
            context.addServletMappingDecoded("/api/*", "JerseyServlet");


            tomcat.start();
            System.out.println("\n=======================================================");
            System.out.println("🚀 Smart Supply Chain System Server is Live!");
            System.out.println("🔗 Base API URL: http://localhost:" + SERVER_PORT + CONTEXT_PATH + "/api");
            System.out.println("=======================================================\n");

            tomcat.getServer().await();
        } catch (LifecycleException e) {
            throw new RuntimeException("Tomcat Embedded Server Loading Failed: " + e);
        }

    }
}