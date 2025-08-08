package com.ApiSPD;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ConfigurableApplicationContext;



@SpringBootApplication
public class ApiSpdApplication {

	public static void main(String[] args) {
		
		System.out.println("Ejecutando APISPD");
		
		// Verificamos si se proporcionan los argumentos esperados
      if (args.length != 3) {
           System.out.println("Se requieren 2 argumentos: xIdLocal, xIdTipoOrden y xIdPeriodo");
           return;
        }
        
        
        int xIdLocal = Integer.parseInt(args[0]);
        int xIdTipoOrden = Integer.parseInt(args[1]);
        int xIdPeriodo = Integer.parseInt(args[2]);
        
//        int xIdLocal = 103;
//        int xIdTipoOrden = 29;
//        int xIdPeriodo = 202503;
        
        
       // Ejecutamos la aplicación Spring y obtenemos el contexto
        ConfigurableApplicationContext ctx = SpringApplication.run(ApiSpdApplication.class, args);

        // Obtenemos el Bean de la clase AppThreadService del contexto de Spring y lo guardamos en la variable "appThreadService"
        AppThreadService appThreadService = ctx.getBean(AppThreadService.class);

        // Asignamos los valores de los argumentos a las variables de AppThreadService
        appThreadService.setXIdLocal(xIdLocal);
        appThreadService.setXIdTipoOrden(xIdTipoOrden);
        appThreadService.setXIdPeriodo(xIdPeriodo);

        // Ejecutamos el método run() de la clase AppThreadService
        appThreadService.run();
        
        System.out.println("Conexión OK");

        // Cerramos el contexto de Spring para liberar recursos, incluida la EntityManagerFactory
        ctx.close();
               
        
	}
	
	

}
