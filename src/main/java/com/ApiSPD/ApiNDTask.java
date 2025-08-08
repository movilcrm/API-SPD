package com.ApiSPD;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.ApiSPD.Projection.TblDctosDTO;
import com.ApiSPD.Service.dbaquamovil.TblDctosService;



@Component
public class ApiNDTask implements Runnable {
	
	 Thread hilo;
	    //
	    private int idLocal;
	    private int idTipoOrden;
	    private int indicador;
	    private int idDcto;
	    private String json;
	    private int idPeriodo;
	    private int idResolucion;
	    private String cufe;
	    private String qr;
	    private String zip;
	    
	    @Autowired
	    TblDctosService tblDctosService;
	    
	    
	    @Override
	    public void run() {

	        System.out.println("ApiNDTask iniciando.");

	        int xTax_id = 7;
	        Integer xType_document_id_ND = 25;    
	        Integer xType_document_id_FACTURA = 24; 
	        double xPorcentajeRteFuente = 2.5;
	        double xPorcentajeRteIva = 15.0;
	        int correction_concept_id = 10; //Nota debito Otros   
	        
	      //---Tipo Persona
	        String xIdPersonaNatural = "C";
	        
	        Integer xIdPersona_juridica = 1;
	        Integer xIdPersona_natural = 2;



	        //
	        org.json.JSONObject objDcto = null;

	        try {

	            org.json.JSONArray arrDcto;

	            //
	            org.json.JSONObject objBilling_reference = new org.json.JSONObject();

	            //
	            org.json.JSONObject objCustomer = new org.json.JSONObject();
	            org.json.JSONObject objTotals = new org.json.JSONObject();
	            
	            //
	            org.json.JSONObject objDiscrepancy_response = new org.json.JSONObject();            

	            //
	            org.json.JSONArray arrInvoice_lines = new org.json.JSONArray();
	            org.json.JSONObject objInvoice_lines;
	            //
	            org.json.JSONArray arrTax_totals_lines;
	            org.json.JSONObject objtax_totals_lines;
	            
	            org.json.JSONObject objAllowance_charges = new org.json.JSONObject();
	            org.json.JSONArray arrAllowance_charges = new org.json.JSONArray();


	            //Consulta NOTA DEBITO
	            List<TblDctosDTO> listaNota = tblDctosService.listaUnDctoFCH(getIdLocal(), getIdTipoOrden(), getIdDcto(), getIndicador());
	            
	            
	            //
	            //int xIdLocalCruce = 0;
	            int xIdTipoOrdenCruce = 0;
	            int xIdDctoCruce = 0;
	            int xIndicador = getIndicador();
	            
	            for(TblDctosDTO nota : listaNota ) {
	            	
	            	xIdTipoOrdenCruce = nota.getIdTipoOrdenCruce();
	            	xIdDctoCruce = nota.getIdDctoCruce();
	            }

	            

	            //CONSULTA FACTURA
	            List<TblDctosDTO> listaFactura = tblDctosService.listaUnDctoFCH(getIdLocal(), xIdTipoOrdenCruce, xIdDctoCruce, xIndicador);
	            
	            
	            //
	            String xPrefijo = "";
	            String xCufe = "";
	            String xFechaDcto = "";
	            
                for(TblDctosDTO factura : listaFactura ) {
	            	
                	xPrefijo = factura.getPrefijo();
                	xCufe = factura.getCufe();
                	xFechaDcto = factura.getFechaDcto();
	            	xIdDctoCruce = factura.getIdDcto();
	            }

	            

	            // Nota credito original	fachadaDctoApi    
                List<TblDctosDTO> listaNotaFCH = null;
	            listaNotaFCH = tblDctosService.listaNotaFCH(getIdLocal(), getIdTipoOrden(), getIdPeriodo(), getIdDcto());
	            
	            String fechaND = "";
	            String Nit_CC = "";
	            String nombreTercero = "";
	            String idCliente = "";
	            String email = "";
	            String telefono = "";
	            String direccion = "";
	            Integer idCiudad = 0;
	            Double VrPago = 0.0;
	            String tipoIdTercero = " ";
	            
                 for(TblDctosDTO notaFCH : listaNotaFCH ) {
	            	
                	 fechaND = notaFCH.getFechaDcto();
                	 Nit_CC = notaFCH.getCC_Nit();
                	 nombreTercero = notaFCH.getNombreTercero();
                	 idCliente = notaFCH.getIdCliente();
                	 email = notaFCH.getEmail();
                	 telefono  = notaFCH.getTelefonoFijo();
                	 direccion = notaFCH.getDireccionTercero();
                	 idCiudad = notaFCH.getIdCiudad();
                	 VrPago = notaFCH.getVrPago();
                	 tipoIdTercero = notaFCH.getTipoIdTercero();

	            }
	            
	            
	            
	          //----------------------------------------------- JSON ORGANIZADO ---------------------------------------------------------------------------- 
	            //
	            objDcto = new org.json.JSONObject();
	            
	            
	            
	           // Obtener la fecha actual
		        LocalDate fechaActual = LocalDate.now();

		        // Formatear la fecha como un String
		        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
		        String strFechaDcto = fechaActual.format(formatter);    		        
		        System.out.println("strFechaDcto  es" + strFechaDcto);
		        
		        
		        DateTimeFormatter formatterAnioMes = DateTimeFormatter.ofPattern("yyyy-MM");
		        String fechaAnioMes = fechaActual.format(formatterAnioMes);
		        System.out.println("fechaAnioMes: " + fechaAnioMes);
		        
		        System.out.println("fechaND: " + fechaND);
		        System.out.println("Nit_CC: " + Nit_CC);
		        System.out.println("nombreTercero: " + nombreTercero);
		        System.out.println("idCliente: " + idCliente);
		        
		        if(fechaND == "") {
		        	
		        	fechaND = strFechaDcto;
		        }
		        
		        String xFechaDctoFactura =  xFechaDcto.substring(0, 4) + "-" + xFechaDcto.substring(5, 7) + "-" + xFechaDcto.substring(8, 10);
		        String xfechaNDCorta =  fechaND.substring(0, 4) + "-" + fechaND.substring(5, 7) + "-" + fechaND.substring(8, 10);
		        
		        System.out.println("xfechaNDCorta: " + xfechaNDCorta);
		        
		        
		        //--------------------
	            objDcto.put("is_eqdoc", true);
		        
		        
	            //Encabezado NotaCredito
	            objBilling_reference.put("number", xPrefijo + "" + xIdDctoCruce);
	            objBilling_reference.put("uuid", xCufe);
	            objBilling_reference.put("issue_date", xFechaDctoFactura);
	            objBilling_reference.put("type_document_id", xType_document_id_FACTURA);

	            //
	            objDcto.put("billing_reference", objBilling_reference);
		        
		        
	            objDcto.put("discrepancyresponsecode", 3);
	            objDcto.put("discrepancyresponsedescription", "NOTA DEBITO");
	            objDcto.put("notes", "NOTA DEBITO");
	            objDcto.put("number", getIdDcto());
	            objDcto.put("type_document_id", xType_document_id_ND);
	            objDcto.put("date", strFechaDcto);
	            objDcto.put("prefix", "NDP");
	            objDcto.put("time", "06:00:13");
	            objDcto.put("establishment_name", "Mobile-tic");
	            objDcto.put("establishment_address", "CALLE PRINCIPAL");
	            objDcto.put("establishment_phone", "3045478688");
	            objDcto.put("establishment_municipality", 331);
	            
		        
	            System.out.println("Nit_CC essssss: " + Nit_CC);
	            System.out.println("nombreTercero essssss: " + nombreTercero);
	            System.out.println("idCliente essssss: " + idCliente);
	            System.out.println("idCiudad essssss: " + idCiudad);
		        
	            // Customer
	            objCustomer.put("identification_number",  (Nit_CC == null || 
	            		                                   Nit_CC.isEmpty() || 
                                                           !Nit_CC.trim().matches("\\d{4,}")) 
                                                           ? "99999" 
                                                          : Nit_CC);
	            objCustomer.put("name", nombreTercero.trim() +  idCliente );
	            objCustomer.put("phone", 
	            	    (telefono == null || 
	            	     telefono.isEmpty() || 
	            	     telefono.length() > 20)
	            	    ? "1111111"
	            	    : telefono
	            	);
	            objCustomer.put("address", direccion);
	            objCustomer.put("email", email);
	            objCustomer.put("merchant_registration", "No tiene");
	         //   objCustomer.put("type_document_identification_id", 3);
	            objCustomer.put("dv", getDV(Nit_CC));
	            objCustomer.put("municipality_id", idCiudad);
	            
	            
	          //TIPO PERSONA
                if ( tipoIdTercero.equalsIgnoreCase(xIdPersonaNatural) ) {

                    //
                	//objCustomer.put("type_regime_id", 1);
                    objCustomer.put("type_organization_id", xIdPersona_natural);
                    objCustomer.put("type_document_identification_id", 3);

                } else {
                	
                	//objCustomer.put("type_regime_id", 1);
                    objCustomer.put("type_organization_id", xIdPersona_juridica);
                    objCustomer.put("type_document_identification_id", 6);
                    objCustomer.put("dv", getDV(Nit_CC));

                }

	            //
	            objDcto.put("customer", objCustomer);
	            
	            
	            //allowance_charges
                objAllowance_charges.put("discount_id", 2);
                objAllowance_charges.put("charge_indicator", false);                                        
                objAllowance_charges.put("allowance_charge_reason", "DESCUENTO FAVOR");
                objAllowance_charges.put("amount", "0.00");
                objAllowance_charges.put("base_amount", "1000000.00");
                

                //
                arrAllowance_charges.put(objAllowance_charges);
                //Agrega al JSON general
                objDcto.put("allowance_charges", arrAllowance_charges);
                
                
                
                org.json.JSONObject objtax_totals = new org.json.JSONObject();
	            org.json.JSONArray arrtax_totals = new org.json.JSONArray();
                
                
                //tax_totals
	            objtax_totals.put("tax_id", xTax_id);
	            objtax_totals.put("tax_amount", "0.00");
	            objtax_totals.put("percent", "0.00");
	            objtax_totals.put("taxable_amount", "1.00");
                
	            arrtax_totals.put(objtax_totals);
	            
	            //Agrega al JSON general
                objDcto.put("tax_totals", arrtax_totals);
                
		        
		        
                //--- requested_monetary_totals
                objTotals.put("line_extension_amount", VrPago);
                objTotals.put("tax_exclusive_amount", VrPago);
                objTotals.put("tax_inclusive_amount", VrPago);
                objTotals.put("allowance_total_amount", "0.00");
                objTotals.put("payable_amount", VrPago);

                //
                objDcto.put("requested_monetary_totals", objTotals);
		        
		        
		        
                //--- debit_note_lines           
                objInvoice_lines = new org.json.JSONObject();

                //  
                objInvoice_lines.put("unit_measure_id", 642);
                objInvoice_lines.put("invoiced_quantity", "1.000000");
                objInvoice_lines.put("line_extension_amount", VrPago);
                objInvoice_lines.put("free_of_charge_indicator", false); 
                
                //---
                arrTax_totals_lines = new org.json.JSONArray();  
                //
                objtax_totals_lines = new org.json.JSONObject();  
                // 
                objtax_totals_lines.put("tax_id", xTax_id);
                objtax_totals_lines.put("tax_amount", "0.00");
                objtax_totals_lines.put("taxable_amount", VrPago);               
                objtax_totals_lines.put("percent", "0.00");   

                //
                arrTax_totals_lines.put(objtax_totals_lines);  
                
                //
                objInvoice_lines.put("tax_totals", arrTax_totals_lines);   
                
                
                objInvoice_lines.put("description", "PLU NOTA DEBITO");
                objInvoice_lines.put("code", "9999");
                objInvoice_lines.put("type_item_identification_id", 3);
                objInvoice_lines.put("price_amount", VrPago);
                objInvoice_lines.put("base_quantity", "1.000000");

                //
                objDcto.put("debit_note_lines", arrInvoice_lines);

                //
                arrInvoice_lines.put(objInvoice_lines);
		        
		       
		        
	
	            
	            //System.out.println(objDcto.toString());
	        } catch (Exception ex) {
	        	
	        	System.out.println("Fallò ingreso al Try");
	        	ex.printStackTrace();
	        }

	        try {
	            for (int count = 0; count < 5; count++) {
	                Thread.sleep(100);
	                System.out.println("En ApiNDTask, el recuento es " + count);
	            }
	        } catch (InterruptedException exc) {
	            System.out.println("ApiNDTask interrumpudo.");
	        } finally {


	            
	        	if (objDcto != null) {
	        	    this.setJson(objDcto.toString());
	        	    System.out.println(objDcto.toString());
	        	} else {
	        	    this.setJson(null);  // o "{}"
	        	    System.out.println("No se generó JSON porque no se encontró información válida.");
	        	}   

	            //
	            System.out.println("ApiNDTask terminado.");

	        }
	    }

	    public int getIdDcto() {
	        return idDcto;
	    }

	    public void setIdDcto(int idDcto) {
	        this.idDcto = idDcto;
	    }

	    public String getJson() {
	        return json;
	    }

	    public void setJson(String json) {
	        this.json = json;
	    }

	    public int getIdLocal() {
	        return idLocal;
	    }

	    public void setIdLocal(int idLocal) {
	        this.idLocal = idLocal;
	    }

	    public int getIdTipoOrden() {
	        return idTipoOrden;
	    }

	    public void setIdTipoOrden(int idTipoOrden) {
	        this.idTipoOrden = idTipoOrden;
	    }

	    public int getIndicador() {
	        return indicador;
	    }

	    public void setIndicador(int indicador) {
	        this.indicador = indicador;
	    }

	    public int getIdPeriodo() {
	        return idPeriodo;
	    }

	    public void setIdPeriodo(int idPeriodo) {
	        this.idPeriodo = idPeriodo;
	    }

	    public int getIdResolucion() {
	        return idResolucion;
	    }

	    public void setIdResolucion(int idResolucion) {
	        this.idResolucion = idResolucion;
	    }

	    public String getCufe() {
	        return cufe;
	    }

	    public void setCufe(String cufe) {
	        this.cufe = cufe;
	    }

	    public String getQr() {
	        return qr;
	    }

	    public void setQr(String qr) {
	        this.qr = qr;
	    }

	    public String getZip() {
	        return zip;
	    }

	    public void setZip(String zip) {
	        this.zip = zip;
	    }
	    
		 public int getDV(String idCliente) {

		        //
		        String nit = idCliente;

		        int digito = 0, acum = 0, residuo = 0;
		        char[] nit_array = nit.toCharArray();
		        int[] primos = {3, 7, 13, 17, 19, 23, 29, 37, 41, 43, 47, 53, 39, 67, 71};
		        int max = nit_array.length;

		        //
		        for (int i = 0; i < nit.length(); i++) {
		            acum += Integer.parseInt(String.valueOf(nit_array[max - 1])) * primos[i];
		            max--;
		        }

		        //
		        residuo = acum % 11;

		        //
		        if (residuo > 1) {
		            digito = 11 - residuo;
		        } else {
		            digito = residuo;
		        }
		        return digito;
		    }

}
