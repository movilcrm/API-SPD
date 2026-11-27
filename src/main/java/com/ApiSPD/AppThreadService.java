package com.ApiSPD;

import java.io.File;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.ArrayList;
import java.util.Map;
import java.util.HashMap;
import org.json.JSONObject;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;


import com.ApiSPD.Model.dbaquamovil.TblLocales;
import com.ApiSPD.Projection.TblDctosDTO;
import com.ApiSPD.Service.dbaquamovil.TblDctosService;
import com.ApiSPD.Service.dbaquamovil.TblLocalesService;


import org.springframework.context.ApplicationContext;

//import apisoenacfe.ApiSoenacFE;
//import apisoenacfe.ApiSoenacFETask;

@Service
public class AppThreadService implements Runnable {

	// Se declaran las variables qué serán los parametros
    private Integer xIdLocal  = 0;
    private Integer xIdTipoOrden = 0;
    private Integer xIdPeriodo = 0;

    
    public void setXIdLocal(int xIdLocal) {
        this.xIdLocal = xIdLocal;
    }

    public void setXIdTipoOrden(int xIdTipoOrden) {
        this.xIdTipoOrden = xIdTipoOrden;
    }
    
    public void setXIdPeriodo(int xIdPeriodo) {
        this.xIdPeriodo = xIdPeriodo;
    }
    
    @Autowired
    private ApplicationContext applicationContext;
    
    @Autowired
    TblLocalesService tblLocalesService;
    
    @Autowired
    TblDctosService tblDctosService;
    
    
    
    private static String json;
	
	
	 @Override
	    public void run() {
		 
		 System.out.println("xIdLocal en AppThreadService es " + xIdLocal);
		 System.out.println("xIdTipoOrden en AppThreadService es " + xIdTipoOrden);
		 System.out.println("xIdPeriodo en AppThreadService es " + xIdPeriodo);
		 
		 
		 
		    int xTipoProceso = 1;       // swiche envios new (1) / recupera (2)
	        int xProceso_new = 1;       // nuevos envios
	        int xProceso_qry = 2;       // recupera de qry envvios cupe + qr + zip
	        int xProceso_reg = 3;       // recupera de qry envvios cupe + qr + zip  
	        
	       // TODO code application logic here
	        String xCharSeparator = File.separator;
	        String xFilePathZip = "";
	        String xFilePathQR = "";
	        
	       // Linux
	        if (xCharSeparator.compareTo("/") == 0) {

	            // Linux /home/sw/FileGral/aquamovil              
	            xFilePathZip = "/home/sw" + xCharSeparator + "FileGral" + xCharSeparator + "aquamovil" + xCharSeparator + "zip" + xCharSeparator;
	            xFilePathQR = "/home/sw" + xCharSeparator + "FileGral" + xCharSeparator + "aquamovil" + xCharSeparator + "qr" + xCharSeparator;

	        } else {

	            // Windows                     
	            xFilePathZip = "c:" + xCharSeparator + "proyectoWeb" + xCharSeparator + "FileGral" + xCharSeparator + "aquamovil" + xCharSeparator + "zip" + xCharSeparator;
	            xFilePathQR = "c:" + xCharSeparator + "proyectoWeb" + xCharSeparator + "FileGral" + xCharSeparator + "aquamovil" + xCharSeparator + "qr" + xCharSeparator;

	        }
	        
	        //-- Contantes
	        String TOKEN_REQUEST_URL = "";
	        String TOKEN_BASIC_HIJO = "";
	        String ID_spdID = "";
	        int ID_RESOLUCIONNC = 0;
	        int ID_RESOLUCIONND = 0;
	        String PREFIJO_DCTO = "";
	        String NOMBRE_LOCAL = ""; 
	        int spdPIN = 0;

	        //-- Contantes
	        int xIndicador = 1;
	        int xIdTipoOrdenFactura = 9;
	        int xIdTipoOrdenNC = 29;

	        //
	        boolean xEOF = false;

	        // estado envioFE
	        int xEstadoFEDcto_sinProceso = 0;
	        int xEstadoFEDcto_finalizaOK = 2;
	        int xEstadoFEDcto_finalizaERROR = 3;
	        int xEstadoFEDcto_finaliza = xEstadoFEDcto_finalizaERROR;
	        
	     
	        
	        //--- trae token + resolucion
	        List<TblLocales> infoLocal =  tblLocalesService.ObtenerLocal(xIdLocal);
	        
	        for(TblLocales local : infoLocal ) {
	        	
	        	 TOKEN_BASIC_HIJO = local.getToken();
	             ID_spdID = local.getSpdID();
	             spdPIN = local.getSpdPIN();        
	             ID_RESOLUCIONNC = local.getIdResolucionNC();
	             ID_RESOLUCIONND = local.getIdResolucionND();
	             PREFIJO_DCTO = local.getPrefijo();
	             NOMBRE_LOCAL = local.getNombreLocal(); 
	        }
	        
	        
	        List<TblDctosDTO> listaDctoArr = null;
	        //ArrayList<TblDctosDTO> listaDctoArr = null;
	        
	        Map<Integer, String> jsonPorDcto = new HashMap<>();
	        Map<Integer, String> REQUEST_URL_PorDcto = new HashMap<>();
	     // xProceso_new ( documentos que enviamos x 1era vez )   
	       do {
	    	   
	    	// Factura 
	           if (xIdTipoOrdenFactura == xIdTipoOrden) {

	               //                  
	               //TOKEN_REQUEST_URL = "https://mobile-tic.apifacturacionelectronica.xyz/api/ubl2.1/spd/8b108c75-6713-43e9-868d-4f6e7b38b4c8";
	               //TOKEN_REQUEST_URL = "http://91.99.67.219/api/ubl2.1/eqdoc/c75cb9ca-5625-4236-8106-1b613175cdda";
	               String urlFactura = "http://78.46.19.158/api/ubl2.1/eqdoc";
	               
	               //
	               listaDctoArr = tblDctosService.listaDcto(xIdLocal, xIdPeriodo);

	               //
	               for (int xIndice = 0; xIndice < listaDctoArr.size(); xIndice++) {
	            	   
	            	   System.out.println("Procesando documento " + listaDctoArr.get(xIndice).getIdDcto().intValue());

	                   // #1--Genera Json
	            	   //ApiFETask miHilo1 = ApiFETask.crearYComenzar("#1-Genera Json FRA SPD");
	            	   
	            	   ApiFETask miHilo1 = applicationContext.getBean(ApiFETask.class);

	                   //
	                   miHilo1.setIdLocal(xIdLocal);
	                   miHilo1.setIdTipoOrden(xIdTipoOrdenFactura);
	                   miHilo1.setIdDcto( listaDctoArr.get(xIndice).getIdDcto().intValue());
	                   miHilo1.setIndicador(xIndicador);
	                   miHilo1.setIdPeriodo(xIdPeriodo);
	                   miHilo1.setID_spdID(ID_spdID);
	                   miHilo1.setSpdPIN(spdPIN);                    
	                   miHilo1.setNombreLocal(NOMBRE_LOCAL); 
	                   
	                   // Ejecutar en un hilo nuevo
	                   Thread thread = new Thread(miHilo1, "#1-Genera Json FRA SPD");
	                   thread.start();

	                   // Esperar a que el hilo termine
	                   try {
	                       thread.join();
	                   } catch (InterruptedException e) {
	                       e.printStackTrace();
	                   }

	                   // listaDctoArr.get(xIndice).setJson(miHilo1.getJson());
	                   
	                   Integer idDcto = listaDctoArr.get(xIndice).getIdDcto();
	                   String jsonGenerado = miHilo1.getJson();
	                   

	                   
	                   jsonPorDcto.put(idDcto, jsonGenerado); // Guarda el json generado
	                   REQUEST_URL_PorDcto.put(idDcto, urlFactura);// Guarda la URL

	               }
	           }
	           
	           
	           
	          // Nota Credito/Debito
	            if (xIdTipoOrdenNC == xIdTipoOrden) {
	            	System.out.println("Ingresò a Nota Credito/Debito ");
	            		            		            		            	
	            	listaDctoArr = tblDctosService.listaDctoNC(xIdLocal, xIdPeriodo);
	            		            	
	            	for (int xIndice = 0; xIndice < listaDctoArr.size(); xIndice++) {
	            		
	            		//
	                    int xSignoConcepto_notadebido = 1;
	                    int xSignoConcepto_notacredito = -1;
	                    
	                    System.out.println("idDcto a procesar es " + listaDctoArr.get(xIndice).getIdDcto().intValue());
	            		
	            		
	                  //--- nota debito
	                    if (listaDctoArr.get(xIndice).getSignoConcepto() == xSignoConcepto_notadebido) {
	                    	
	                    	System.out.println("idDcto a procesar en NOTA DEBITO ES: " + listaDctoArr.get(xIndice).getIdDcto().intValue());

	                        //
	                        //TOKEN_REQUEST_URL = "http://91.99.67.219/api/ubl2.1/debit-note/c75cb9ca-5625-4236-8106-1b613175cdda";
	                        String urlNotaDebito  = "http://78.46.19.158/api/ubl2.1/debit-note";

	                        // #1--Genera Json    
	                        ApiNDTask miHiloNotaDB = applicationContext.getBean(ApiNDTask.class);
	                        

	                        //
	                        miHiloNotaDB.setIdLocal(xIdLocal);
	                        miHiloNotaDB.setIdTipoOrden(xIdTipoOrdenNC);
	                        miHiloNotaDB.setIdDcto(listaDctoArr.get(xIndice).getIdDcto().intValue());
	                        miHiloNotaDB.setIndicador(xIndicador);
	                        miHiloNotaDB.setIdPeriodo(xIdPeriodo);
	                        miHiloNotaDB.setIdResolucion(ID_RESOLUCIONND);

	                       // Ejecutar en un hilo nuevo
			                Thread thread = new Thread(miHiloNotaDB, "-Genera Json ND");
			                thread.start();
			                
			                // Esperar a que el hilo termine
			                   try {
			                       thread.join();
			                   } catch (InterruptedException e) {
			                       e.printStackTrace();
			                   }

	                        //
			                   Integer idDcto = listaDctoArr.get(xIndice).getIdDcto();
			                   String jsonGenerado = miHiloNotaDB.getJson();
			                   System.out.println("idDcto en  miHiloNotaDB es " + idDcto);
			                   System.out.println("jsonGenerado en  miHiloNotaDB es " + jsonGenerado);
			                   
			                   
			                   
			                   jsonPorDcto.put(idDcto, jsonGenerado); // Guarda el json generado
			                   REQUEST_URL_PorDcto.put(idDcto, urlNotaDebito);// Guarda la URL

	                    }
	                    
	                    
	                    //--- nota credito
	                    if (listaDctoArr.get(xIndice).getSignoConcepto() == xSignoConcepto_notacredito) {
	                    	
	                    	System.out.println("idDcto a procesar en NOTA CREDITO ES: " + listaDctoArr.get(xIndice).getIdDcto().intValue());

	                        //
	                        //TOKEN_REQUEST_URL = "http://apidian2024.oo/api/ubl2.1/credit-note/c75cb9ca-5625-4236-8106-1b613175cdda";
	                    	
	                    	String urlNotaCredito = "http://78.46.19.158/api/ubl2.1/credit-note";

	                        // #1--Genera Json    
	                        ApiNCTask miHiloNotaNC = applicationContext.getBean(ApiNCTask.class);
	                        

	                        //
	                        miHiloNotaNC.setIdLocal(xIdLocal);
	                        miHiloNotaNC.setIdTipoOrden(xIdTipoOrdenNC);
	                        miHiloNotaNC.setIdDcto(listaDctoArr.get(xIndice).getIdDcto().intValue());
	                        miHiloNotaNC.setIndicador(xIndicador);
	                        miHiloNotaNC.setIdPeriodo(xIdPeriodo);
	                        miHiloNotaNC.setIdResolucion(ID_RESOLUCIONND);

	                       // Ejecutar en un hilo nuevo
			                Thread thread = new Thread(miHiloNotaNC, "-Genera Json NC");
			                thread.start();
			                
			                // Esperar a que el hilo termine
			                   try {
			                       thread.join();
			                   } catch (InterruptedException e) {
			                       e.printStackTrace();
			                   }

	                        //
			                   Integer idDcto = listaDctoArr.get(xIndice).getIdDcto();
			                   String jsonGenerado = miHiloNotaNC.getJson();
			                   System.out.println("idDcto en  miHiloNotaDB es " + idDcto);
			                   System.out.println("jsonGenerado en  miHiloNotaNC es " + jsonGenerado);
			                   
			                   jsonPorDcto.put(idDcto, jsonGenerado); // Guarda el json generado
			                   REQUEST_URL_PorDcto.put(idDcto, urlNotaCredito);// Guarda la URL

	                    }
          		
	            		
	            	}	            	    	
	            	
	            }
	           
	           
	           
	           
	           
	           
	           
	           
	           
	           
	           
	           
	           
	         //--
	            if (listaDctoArr.size() == 0) {
	                xEOF = true;
	            }
	            
	            
	          //Se valida si el JSON generado es NULL
	            for (String valor : jsonPorDcto.values()) {
	                System.out.println(valor);
	                
	                if(valor == null) {
	                	System.out.println("JSON nulo, vacío o inválido.");
	                	xEOF = true;
	                	return;
	                }
	            }
	           
	           
	            //Map para gaurdar la respuesta de la DIAN
	            Map<Integer, JSONObject> respuestaPorDcto = new HashMap<>();
	            
	            // #2-Envia DIAN 
	            for (int xIndice = 0; xIndice < listaDctoArr.size(); xIndice++) {
	            	
	            	Integer idDcto = listaDctoArr.get(xIndice).getIdDcto(); //Obtenemos el idDcto del Query listaDctoArr

	                String exception = "ok";  
	                
	                org.json.JSONObject jsonObject = null;
	                
	                int xEnvioFE = 0;
	                System.out.println("TOKEN_BASIC_HIJO es " + TOKEN_BASIC_HIJO);

	                if (exception.equals("ok")) {
	                	
	                	jsonPorDcto.forEach((id, json) -> {
	                	    System.out.println("ID Documento: " + id);
	                	    System.out.println("JSON Generado:\n" + json);
	                	    System.out.println("----------------------------");
	                	});
	                	
	                	
	                    String json = jsonPorDcto.get(idDcto); // Obtenemos el json del idDcto  guardado en el Map
	                    System.out.println("json es " + json);
	                    
	                    String URL = REQUEST_URL_PorDcto.get(idDcto);


	                    // #2-Envia DIAN	                	
	                	ApiFEGenerador miHilo2 = applicationContext.getBean(ApiFEGenerador.class);
	                	
	                	System.out.println("TOKEN_REQUEST_URL es " + TOKEN_REQUEST_URL);
	                	System.out.println("URL es " + URL);

	                    miHilo2.setToken(TOKEN_BASIC_HIJO);
	                    miHilo2.setLink(URL);
	                    miHilo2.setJson(json);	                    
	                    
	                    // Ejecutar en un hilo nuevo
		                Thread thread = new Thread(miHilo2, "#2-Envia DIAN");
		                thread.start();
		                
		                // Esperar a que el hilo termine
		                   try {
		                       thread.join();
		                   } catch (InterruptedException e) {
		                       e.printStackTrace();
		                   }

	                    //Se obtiene respuesta de la DIAN
	                    String xReponse = miHilo2.getJsonresponse();
	                    System.out.println("xReponse es " + xReponse);

	                    //         
	                    int xEnvioFE_Dian = 2; //con FE Dian ( cufe + qr + zip )         
	                    int xEnvioFE_error = 3; // rechazada Dian
	                    int xEnvioFE_ok = 1; // Pdf + qr + zip             
	                    int xEnvioFE_mail = 4; // enviada mail         
	                    int xEnvioFE_cumplido = 5; // enviada mail    
	                    
                        
	                    // Valida si json es vacio o null 
	                    if (json != null && !json.trim().isEmpty() && !json.trim().equals("{}")) {
	                    	
	                    //
	                    if (xReponse.compareTo("ERROR") != 0) {
	                    	System.out.println("Ingresò al if despues de respuesta");

	                        //Se configura la respuesta en un json 
	                        jsonObject = new org.json.JSONObject(xReponse);
	                        
	                     // Validación de "success": false
	                        if (jsonObject.has("success") && !jsonObject.getBoolean("success")) {
	                            System.out.println("❌ Error en respuesta DIAN: success = false");
	                            exception = "rechazada DIAN";
	                            xEnvioFE = xEnvioFE_error;

	                            // #3-Actualiza BD
	    		                ApiDBTask miHilo3 = applicationContext.getBean(ApiDBTask.class);

	    		                //
	    		                miHilo3.setIdLocal(xIdLocal);
	    		                miHilo3.setIdTipoOrden(xIdTipoOrden);
	    		                miHilo3.setIndicador(xIndicador);
	    		                
	    		                
	    		              //Obtenemos la respuesta de la DIAN 
                                JSONObject respuesta = jsonObject ;
                                System.out.println("respuesta esssss: " + respuesta);
                                
                                String message = "";
	    		                String cufe_cude = "";
	    		                
	    		                if (respuesta != null) {
	    		                  message = respuesta.get("message").toString();		    		   	            
	    		                    
	    		                }		    		                
	    		                
	    		                // Validamos si ya fue enviando antes
	    		                if (message.contains("Este documento ya fue enviado anteriormente")) {
	    		                	//Obtebemos el cune
	    		                	
	    		                	 // Factura
	    		   	                if(xIdTipoOrdenFactura == xIdTipoOrden) {	    		   	                	
	    		   	                	cufe_cude = respuesta.get("cufe").toString();
	    		   	                	xEnvioFE = xEnvioFE_Dian;
	    		   	                }
	    		   	                
	    		   	                // Nota DB/CD
	    		                       if(xIdTipoOrdenNC == xIdTipoOrden) {
	    		   	                	
	    		   	                	cufe_cude = respuesta.get("cude").toString();
	    		   	                	xEnvioFE = xEnvioFE_Dian;
	    		   	                }
	    		                	
	    		                }else {
	    		                	
	    		                	xEnvioFE = xEnvioFE_error;
	    		                }
	    		                

	    		                String Qr = "";
	    		                String Zip = "";
	    		                
	    		                miHilo3.setIdDcto(listaDctoArr.get(xIndice).getIdDcto()); // iddcto   
	    		                miHilo3.setCufe(cufe_cude);
	    		                miHilo3.setQr(Qr);
	    		                miHilo3.setZip(Zip);
	    		                miHilo3.setEnvioFE(xEnvioFE); // O el valor que hayas determinado

	    		               // Ejecutar en un hilo nuevo
	    		                Thread threadBD = new Thread(miHilo3, "#3-Actualiza BD");
	    		                threadBD.start();
	    		                
	    		                // Esperar a que el hilo termine
	    		                   try {
	    		                	   threadBD.join();
	    		                   } catch (InterruptedException e) {
	    		                       e.printStackTrace();
	    		                   }
	                            
	                            continue; // Salta al siguiente documento en la lista
	                            
	                        }
	                        
	                        org.json.JSONObject ResponseDian = jsonObject.getJSONObject("ResponseDian");
	                        org.json.JSONObject Envelope = ResponseDian.getJSONObject("Envelope");
	                        org.json.JSONObject body = Envelope.getJSONObject("Body");
	                        org.json.JSONObject response = body.getJSONObject("SendBillSyncResponse");
	                        org.json.JSONObject result = response.getJSONObject("SendBillSyncResult");

	                        boolean xIsValid = Boolean.parseBoolean(result.getString("IsValid"));
	                        

	                        if (xIsValid) {	                        		                        	
	                        	// No hay errores, se procesó correctamente
	                            System.out.println("Documento aceptado por la DIAN");

	                            //Guardamos la respuesta en el map
	                            respuestaPorDcto.put(idDcto, jsonObject);
	                            xEnvioFE = xEnvioFE_Dian;
	                            xEstadoFEDcto_finaliza = xEstadoFEDcto_finalizaOK;
	                        	

	                        } else {
	                        	 // Hay errores en la respuesta de la DIAN
	                            
	                            System.out.println("❌ Documento rechazado por la DIAN");
	                            System.out.println("➡ StatusMessage: " + result.optString("StatusMessage"));
	                            System.out.println("➡ ErrorMessage: " + result.optJSONObject("ErrorMessage").optString("string"));

	                            //Guardamos la respuesta en el map
	                            respuestaPorDcto.put(idDcto, jsonObject);
	                            exception = "rechazada DIAN";
	                            xEnvioFE = xEnvioFE_error;
	                        }

	                      } else {

	                          //                 
	                           exception = "rechazada DIAN";
	                          xEnvioFE = xEnvioFE_error;

	                     }
	                    
	                  } else {

	                     //   
	                	 System.out.println("JSON VACIO O NULL");
	                     exception = "rechazada DIAN";
	                     xEnvioFE = xEnvioFE_error;

	                  }
	                    

	                }

	                // #3-Actualiza BD
	                //ApiSoenacDBTask miHilo3 = ApiSoenacDBTask.crearYComenzar("#3-Actualiza BD");
	                ApiDBTask miHilo3 = applicationContext.getBean(ApiDBTask.class);
	                

	                //
	                miHilo3.setIdLocal(xIdLocal);
	                miHilo3.setIdTipoOrden(xIdTipoOrden);
	                miHilo3.setIndicador(xIndicador);

	                //         
	                
	                JSONObject respuesta = respuestaPorDcto.get(idDcto);
	                
	                String cufe_cude = "";
	                String Qr = "";
	                String Zip = "";
	                
	                if (respuesta != null) {
	                	
	   	                // Factura
	   	                if(xIdTipoOrdenFactura == xIdTipoOrden) {
	   	                	
	   	                	cufe_cude = respuesta.get("cufe").toString();
	   	                	Qr = respuesta.get("QRStr").toString();
	   	                	Zip = respuesta.get("attacheddocument").toString();
	   	                }
	   	                
	   	                // Nota DB/CD
	                       if(xIdTipoOrdenNC == xIdTipoOrden) {
	   	                	
	   	                	cufe_cude = respuesta.get("cude").toString();
	   	                	Qr = respuesta.get("QRStr").toString();
	   	                	Zip = respuesta.get("attacheddocument").toString();
	   	                }
	                    
	                } else {
	                    System.out.println("❌ La respuesta para idDcto " + idDcto + " no existe en el Map respuestaPorDcto.");
	                }
	                

	                           
	                
	                miHilo3.setIdDcto(listaDctoArr.get(xIndice).getIdDcto()); // iddcto   
	                miHilo3.setCufe(cufe_cude);
	                miHilo3.setQr(Qr);
	                miHilo3.setZip(Zip);
	                miHilo3.setEnvioFE(xEnvioFE); // O el valor que hayas determinado


	               // Ejecutar en un hilo nuevo
	                Thread thread = new Thread(miHilo3, "#3-Actualiza BD");
	                thread.start();
	                
	                // Esperar a que el hilo termine
	                   try {
	                       thread.join();
	                   } catch (InterruptedException e) {
	                       e.printStackTrace();
	                   }
	                   
	                   

	                // #4-GeneradorQR
	                if (exception.equals("ok")) {

	                    //
	                    //ApiSoenacFEGeneradorQR miHilo4 = ApiSoenacFEGeneradorQR.crearYComenzar("#4-GeneradorQR");
	                    ApiFEGeneradorQR miHilo4 = applicationContext.getBean(ApiFEGeneradorQR.class);
	                    	                    

	                    //
	                    miHilo4.setIdLocal(xIdLocal);
	                    miHilo4.setIdTipoOrden(xIdTipoOrden);
	                    miHilo4.setIndicador(xIndicador);
	                    miHilo4.setIdDcto(listaDctoArr.get(xIndice).getIdDcto());
	                    miHilo4.setPathQr(xFilePathQR);
	                    miHilo4.setPathZip(xFilePathZip);
	                    miHilo4.setCharSeparator(xCharSeparator);
	                    miHilo4.setZip(respuesta.get("attacheddocument").toString());

	                    //         
	                    miHilo4.setIdDcto(listaDctoArr.get(xIndice).getIdDcto()); // CUFE                

	                    // Ejecutar en un hilo nuevo
		                Thread threadHilo4 = new Thread(miHilo4, "#4-GeneradorQR");
		                threadHilo4.start();
		                
		                // Esperar a que el hilo termine
		                   try {
		                	   threadHilo4.join();
		                   } catch (InterruptedException e) {
		                       e.printStackTrace();
		                   }

	                }

	            }

	     } while ((!xEOF) && (xTipoProceso == xProceso_new));
	        
	      
	       
	       
	        
	        
	 }   
		 
	 
	 
	 public static String getJson() {
	        return json;
	    }

	    public static void setJson(String aJson) {
	        json = aJson;
	    }
	 
		 
	 

}
