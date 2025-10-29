package servlets;

import config.Config;
import config.HsqlDataSource;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.ServletRegistration;
import jakarta.servlet.annotation.WebListener;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

@WebListener
public class OrderListener implements ServletContextListener {

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        var ctx = new AnnotationConfigApplicationContext(Config.class, HsqlDataSource.class);
        sce.getServletContext().setAttribute("ctx", ctx);
        ServletRegistration reg = sce.getServletContext().addServlet("FrontController", new FrameworkServlet(ctx));
        reg.addMapping("/api/v2/*");
    }

    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        var ctx = (AnnotationConfigApplicationContext) sce.getServletContext().getAttribute("ctx");
        if (ctx != null) {
            ctx.close();
        }
    }
}
