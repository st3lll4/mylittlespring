package config;

import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Import;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;

@Import(Config.class)
@ComponentScan(basePackages = {"controllers"})
public class MvcConfig {}