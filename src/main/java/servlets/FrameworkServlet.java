package servlets;

import com.fasterxml.jackson.databind.ObjectMapper;
import framework.annotations.Delete;
import framework.annotations.Get;
import framework.annotations.MyController;
import framework.annotations.Post;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import models.Order;
import org.springframework.context.ApplicationContext;

import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.stream.Collectors;

public class FrameworkServlet extends HttpServlet {
    private final ApplicationContext ctx;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public FrameworkServlet(ApplicationContext springContext) {
        this.ctx = springContext;
    }

    @Override
    protected void service(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String path = req.getRequestURI();
        String httpMethod = req.getMethod();
        var beans = ctx.getBeansWithAnnotation(MyController.class);

        for (var bean : beans.values()) {
            Method targetMethod = findMethod(bean, httpMethod);
            if (targetMethod != null) {
                Object arg = extractArgument(req, path, targetMethod, httpMethod);
                Object result = invokeMethod(bean, targetMethod, arg);
                writeJson(resp, result);
                return;
            }
        }
    }

    private Method findMethod(Object bean, String httpMethod) {
        for (var method : bean.getClass().getDeclaredMethods()) {
            if (matchesAnnotation(method, httpMethod)) {
                return method;
            }
        }
        return null;
    }

    private Object extractArgument(HttpServletRequest req, String path, Method method, String httpMethod) throws IOException {
        if ("POST".equals(httpMethod)) {
            String input = req.getReader().lines().collect(Collectors.joining("\n"));
            return objectMapper.readValue(input, Order.class);
        } else if ((httpMethod.equals("GET") || httpMethod.equals("DELETE")) && method.getParameterCount() > 0) {
            return getId(path);
        }
        return null;
    }

    private boolean matchesAnnotation(Method method, String httpMethod) {
        return (httpMethod.equals("GET") && method.getAnnotation(Get.class) != null)
                || (httpMethod.equals("POST") && method.getAnnotation(Post.class) != null)
                || (httpMethod.equals("DELETE") && method.getAnnotation(Delete.class) != null);
    }

    private Object invokeMethod(Object bean, Method method, Object arg) {
        try {
            if (arg != null) {
                return method.invoke(bean, arg);
            }
            else {
                return method.invoke(bean);
            }
        } catch (IllegalAccessException | InvocationTargetException e) {
            throw new RuntimeException(e);
        }
    }

    private void writeJson(HttpServletResponse resp, Object result) throws IOException {
        resp.setContentType("application/json");
        resp.getWriter().write(objectMapper.writeValueAsString(result));
    }

    private int getId(String path) {
        String[] parts = path.split("/");
        return Integer.parseInt(parts[parts.length - 1]);
    }
}
