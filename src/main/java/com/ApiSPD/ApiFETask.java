package com.ApiSPD;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.ApiSPD.Projection.TblDctosDTO;
import com.ApiSPD.Projection.TblDctosDTO2;
import com.ApiSPD.Service.dbaquamovil.TblDctosService;
import com.ApiSPD.Service.dbaquamovil.TblTercerosService;

@Component
public class ApiFETask implements Runnable {
	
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
    private String nombreLocal;
    private String ID_spdID;
    private int spdPIN;

    @Autowired
    TblDctosService tblDctosService;
    
    @Autowired
    TblTercerosService tblTercerosService;

    @Override
    public void run() {

        //System.out.println(hilo.getName() + " iniciando.");

        //
        int xIdRuta = 1;

        //String xIdCliente = "'5460','5470'";
        //
        //int xResolution_id = 4;  // 4-produccion      
        double xPorcentajeRteFuente = 2.5;
        double xPorcentajeRteIva = 15.0;
        int xCountry_id = 46;
        //--
        int xPayment_form_id = 2;   // 2-credito , 1-contado
       // int xPayment_method_id = 10; // 10-efectivo
       // int xPayment_method_id = 31; // 31-Transferencia Débito
        int xPayment_method_id = 75; // 75-Acuerdo mutuo

        //
        int xType_operation_id = 28;
        int xType_document_id = 24;
        String xResidential_stratum_id = "1";    // estrato
        int xType_use_id = 1;               // clase uso   
        String xPrefixResolution = "SPD";
        int xFromResolution = 1;
        int xToResolution = 10000000;
        String xIdSoftware = getID_spdID();
        int xPinSoftware = getSpdPIN();
        
        String resolution_number = "SPD";
        String payment_reference = "11111111111-22-33333333";
        String office_lending_company = "OFICINA DE RECAUDO";
        String contract_number = "11111";
        String duration_of_the_billing_cycle = "1.00";
        
        //---Tipo Persona
        String xIdPersonaNatural = "C";
        
        Integer xIdPersona_juridica = 1;
        Integer xIdPersona_natural = 2;


        //org.json.JSONArray arrDcto = new org.json.JSONArray();
        org.json.JSONObject objDcto = new org.json.JSONObject();
        
        
        System.out.println("getIdLocal() " + getIdLocal());
        System.out.println("getIdTipoOrden() " + getIdTipoOrden());
        System.out.println("getIdDcto() " + getIdDcto());
        System.out.println("xPorcentajeRteFuente " + xPorcentajeRteFuente);
        System.out.println("xPorcentajeRteIva " + xPorcentajeRteIva);
        System.out.println("tblDctosService es " + tblDctosService);

        System.out.println("Antes del Try");

        try {

        	
        	List<TblDctosDTO2> listaDctoArr = tblDctosService.listaDctoESP(getIdLocal(), getIdPeriodo(), getIdDcto(), xPorcentajeRteFuente, xPorcentajeRteIva);
        	System.out.println("listaDctoArr es " + listaDctoArr);
        	
        	DecimalFormat Sf2 = new DecimalFormat("############.00");
        	DecimalFormat Sf0 = new DecimalFormat("############");
        	
        	String fechaDcto = "";
        	String fechaVcto = "";
        	
        	for(TblDctosDTO2 dcto : listaDctoArr) {
        		
        		fechaDcto = dcto.getFechaDcto();
        		fechaVcto = dcto.getFechaConRecargo();
        		
        	}
             String fechaDctoCorta =  fechaDcto.substring(0, 4) + "-" + fechaDcto.substring(5, 7) + "-" + fechaDcto.substring(8, 10);
             String fechaVctoCorta =  fechaVcto.substring(0, 4) + "-" + fechaVcto.substring(5, 7) + "-" + fechaVcto.substring(8, 10);
            


            //
            org.json.JSONArray arrAllowance_charges = new org.json.JSONArray();
            org.json.JSONObject objInvoice_lines = new org.json.JSONObject();
            org.json.JSONArray arrInvoice_lines = new org.json.JSONArray();
            org.json.JSONObject objAllowance_charges = new org.json.JSONObject();
            org.json.JSONObject objCustomer = new org.json.JSONObject();
            org.json.JSONObject objTotals = new org.json.JSONObject();

            //org.json.JSONObject objtax_totals_lines = new org.json.JSONObject();
            //org.json.JSONArray arrTax_totals_lines = new org.json.JSONArray();
            //org.json.JSONObject objTax_totals = new org.json.JSONObject();
            //org.json.JSONArray arrTax_totals = new org.json.JSONArray();
            org.json.JSONObject objPayment_forms = new org.json.JSONObject();
            org.json.JSONArray arrPayment_forms = new org.json.JSONArray();

            org.json.JSONObject objResolution = new org.json.JSONObject();
            org.json.JSONObject objSoftware_manufacturer = new org.json.JSONObject();
            org.json.JSONObject objEnvironment = new org.json.JSONObject();

            //
            double xIdDctoAllControl = 0.0;
            int xDiscount_id = 2;
            boolean xOkDeudaAnterior = false;
            
            System.out.println("Antes del for");
            System.out.println("size: " + listaDctoArr.size());

            // recorre DctoAllControl 
            for (int xIndice = 0; xIndice < listaDctoArr.size(); xIndice++) {
            	
            	
            	Double vrVentaUnitarioSinIva = listaDctoArr.get(xIndice).getVrVentaUnitarioSinIva();
            	BigDecimal vrBaseDecimal = new BigDecimal(vrVentaUnitarioSinIva);
                String VrVentaUnitarioSinIvaSf2 = Sf2.format(vrBaseDecimal.setScale(2, BigDecimal.ROUND_HALF_EVEN).doubleValue()).replace(',', '.');
                
                Integer idPlu = listaDctoArr.get(xIndice).getIdPlu();
                String IdPluSf0 = Sf0.format(idPlu);
                
//                String nombreTipoNegativo = listaDctoArr.get(xIndice).getNombreTipoNegativo();
//                BigDecimal vrBaseDecimalTipoNvativo = new BigDecimal(nombreTipoNegativo);
//                String vrTipoNegativoSf2 = Sf2.format(vrBaseDecimalTipoNvativo.setScale(2, BigDecimal.ROUND_HALF_EVEN).doubleValue()).replace(',', '.');

                System.out.println("idDcto: " + listaDctoArr.get(xIndice).getIdDcto());
                
                // Factura nueva
                if (xIdDctoAllControl != listaDctoArr.get(xIndice).getIdDcto()) {
                	
                	System.out.println("Ingresò al primer if de ApiFETask");

                    //
                    if (objDcto.length() > 0) {

                        //
                        objDcto.put("customer", objCustomer);
                        objDcto.put("legal_monetary_totals", objTotals);

                        //
                        if (arrAllowance_charges.length() > 0) {

                            objDcto.put("allowance_charges", arrAllowance_charges);

                        }

                        objDcto.put("payment_form", arrPayment_forms);
                        objDcto.put("invoice_lines", arrInvoice_lines);

                        // adicionar dcto ===> array dcto
                        //arrDcto.put(objDcto);
                        // ---limpiar object + array
                        objDcto = null;
                        objDcto = new org.json.JSONObject();

                        // limpiar object + array
                        objCustomer = null;
                        objCustomer = new org.json.JSONObject();
                        //
                        objTotals = null;
                        objCustomer = new org.json.JSONObject();
                        //
                        arrAllowance_charges = null;
                        arrAllowance_charges = new org.json.JSONArray();
                        //
                        arrInvoice_lines = null;
                        arrInvoice_lines = new org.json.JSONArray();

                        //
                        arrPayment_forms = null;
                        arrPayment_forms = new org.json.JSONArray();
                        //
                        objPayment_forms = null;
                        objPayment_forms = new org.json.JSONObject();

                    }
                    
                    
 //----------------------------------------------- JSON ORGANIZADO ----------------------------------------------------------------------------  
                    
                    
                    // Obtener la fecha actual
    		        LocalDate fechaActual = LocalDate.now();

    		        // Formatear la fecha como un String
    		        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    		        String strFechaDcto = fechaActual.format(formatter);    		        
    		        System.out.println("strFechaDcto  es" + strFechaDcto);
    		        
    		        
    		        DateTimeFormatter formatterAnioMes = DateTimeFormatter.ofPattern("yyyy-MM");
    		        String fechaAnioMes = fechaActual.format(formatterAnioMes);
    		        System.out.println("fechaAnioMes: " + fechaAnioMes);
    		        
    		        
                    
                    objDcto.put("number", listaDctoArr.get(xIndice).getIdDcto());
                    objDcto.put("type_document_id", xType_document_id);
                    objDcto.put("type_operation_id", xType_operation_id);
                    //objDcto.put("date", fechaDctoCorta);
                    objDcto.put("date", strFechaDcto);
                    objDcto.put("time", "04:08:12");
                    objDcto.put("resolution_number", resolution_number);
                    objDcto.put("prefix", xPrefixResolution);
                    objDcto.put("foot_note", "Proceso de facturación y recaudo a cargo de " + getNombreLocal());                    
                    objDcto.put("last_valid_payment_date", fechaVctoCorta);
                    objDcto.put("stratum_id", xResidential_stratum_id);
                    objDcto.put("payment_reference", payment_reference); // Revisar de donde llenar este dato 
                    
                    
                    objSoftware_manufacturer.put("name", "mobile-tic sas");
                    objSoftware_manufacturer.put("business_name", "mobile-tic sas");
                    objSoftware_manufacturer.put("software_name", "aquamovil");
                    //--
                    objDcto.put("software_manufacturer", objSoftware_manufacturer);
                    
                    
                    org.json.JSONArray arrSPD = new org.json.JSONArray();
                    org.json.JSONObject objSPDItem = new org.json.JSONObject();

                    // ---- agency_information
                    org.json.JSONObject objAgencyInfo = new org.json.JSONObject();
                    objAgencyInfo.put("type_spd_id", 1);
                    objAgencyInfo.put("office_lending_company", office_lending_company);
                    objAgencyInfo.put("contract_number", contract_number);
                    objAgencyInfo.put("issue_date", fechaAnioMes);
                    objAgencyInfo.put("note", "Proceso de facturación y recaudo a cargo de " + getNombreLocal());

                    objSPDItem.put("agency_information", objAgencyInfo);

                    // ---- subscriber_party
                    org.json.JSONObject objSubscriberParty = new org.json.JSONObject();
                    objSubscriberParty.put("party_name", listaDctoArr.get(xIndice).getNombreTercero().trim());
                    objSubscriberParty.put("street_name", listaDctoArr.get(xIndice).getDireccionTercero().trim());
                    objSubscriberParty.put("additional_street_name", listaDctoArr.get(xIndice).getDireccionTercero().trim());
                    objSubscriberParty.put("municipality_id", listaDctoArr.get(xIndice).getIdCiudad());
                    objSubscriberParty.put("stratum", xResidential_stratum_id);
                    objSubscriberParty.put("email", listaDctoArr.get(xIndice).getEmail());

                    objSPDItem.put("subscriber_party", objSubscriberParty);

                    // ---- subscriber_consumption
                    org.json.JSONObject objSubscriberConsumption = new org.json.JSONObject();
                    objSubscriberConsumption.put("duration_of_the_billing_cycle", "0.00");
                    objSubscriberConsumption.put("consumption_section_note", "Proceso de facturación y recaudo a cargo de " + getNombreLocal());
                    objSubscriberConsumption.put("total_metered_unit_id", 864);
                    objSubscriberConsumption.put("total_metered_quantity", "0.00");// Metros cubicos consumidos
                    objSubscriberConsumption.put("consumption_payable_amount", "0.00");
                    objSubscriberConsumption.put("consumption_price_quantity", "0.00");
                    objSubscriberConsumption.put("partial_line_extension_amount", "0.00");

                    // ---- unstructured_price
                    org.json.JSONObject objUnstructuredPrice = new org.json.JSONObject();
                    objUnstructuredPrice.put("price_amount", "0.00");
                    objUnstructuredPrice.put("base_quantity", "0.00");

                    objSubscriberConsumption.put("unstructured_price", objUnstructuredPrice);

                    // ---- consumption_history
                    // Obtenenemos el historico de consumo para alimentar el array de consumption_history del JSON
                    String historicoConsumo = tblTercerosService.obtenerHistoricoConsumo(idLocal, listaDctoArr.get(xIndice).getIdCliente());
                    System.out.println("historicoConsumo es " + historicoConsumo);
                    
                    
                   // Crear el array JSON de consumption_history
                    org.json.JSONArray arrConsumptionHistory = new org.json.JSONArray();
                    
                    //Se verifica si historial de consumo es null
                    if(historicoConsumo == null || historicoConsumo.isEmpty()) {
                    	
                    	org.json.JSONObject obj = new org.json.JSONObject();
                        obj.put("total_invoiced_quantity", 0.00);
                        obj.put("start_date", "2025-01-01");
                        obj.put("end_date", "2025-01-28");
                        obj.put("duration_measure", "28");

                        arrConsumptionHistory.put(obj);
                    	
                    	
                    }else {
                    	
                    	List<String> periodos = new ArrayList<>();
                        List<String> consumos = new ArrayList<>();

                        Pattern pattern = Pattern.compile("c(\\d{6})g(\\d+\\.\\d+)");
                        Matcher matcher = pattern.matcher(historicoConsumo);

                        while (matcher.find()) {
                            periodos.add(matcher.group(1));   // Ej: 202409
                            consumos.add(matcher.group(2));   // Ej: 11.00
                        }

                        

                        for (int i = 0; i < periodos.size(); i++) {
                            String periodo = periodos.get(i);
                            String consumo = consumos.get(i);

                            String anio = periodo.substring(0, 4);
                            String mes = periodo.substring(4, 6);

                            String startDate = anio + "-" + mes + "-01";
                            String endDate = anio + "-" + mes + "-28";
                            System.out.println("endDate es " + endDate);

                            org.json.JSONObject obj = new org.json.JSONObject();
                            obj.put("total_invoiced_quantity", consumo);
                            obj.put("start_date", startDate);
                            obj.put("end_date", endDate);
                            obj.put("duration_measure", "28");

                            arrConsumptionHistory.put(obj);
                        }
                    	
                    }

                    

                    // Incluir en subscriber_consumption
                    objSubscriberConsumption.put("consumption_history", arrConsumptionHistory);

                    // Agrega al spd item
                    objSPDItem.put("subscriber_consumption", objSubscriberConsumption);

                    // Agrega el objeto completo al array "spd"
                    arrSPD.put(objSPDItem);
                    
                    // Finalmente, agrega al JSON general
                    objDcto.put("spd", arrSPD);
                    
                    
                    // Customer
                    objCustomer.put("identification_number",  (listaDctoArr.get(xIndice).getCC_Nit() == null || 
                    	                                       listaDctoArr.get(xIndice).getCC_Nit().trim().isEmpty() || 
                    	                                       !listaDctoArr.get(xIndice).getCC_Nit().trim().matches("\\d{4,}")) 
                    	                                       ? "99999" 
                    	                                       : listaDctoArr.get(xIndice).getCC_Nit().trim());
                    objCustomer.put("name", listaDctoArr.get(xIndice).getNombreTercero().trim() + "(" + listaDctoArr.get(xIndice).getIdCliente() + ")");
                    objCustomer.put("phone", 
                    	    (listaDctoArr.get(xIndice).getTelefonoFijo() == null || 
                    	     listaDctoArr.get(xIndice).getTelefonoFijo().trim().isEmpty() || 
                    	     listaDctoArr.get(xIndice).getTelefonoFijo().length() > 20)
                    	    ? "1111111"
                    	    : listaDctoArr.get(xIndice).getTelefonoFijo()
                    	);
                    objCustomer.put("address", listaDctoArr.get(xIndice).getDireccionTercero().trim());
                    objCustomer.put("email", listaDctoArr.get(xIndice).getEmail());
                    objCustomer.put("merchant_registration", "No tiene");
                    objCustomer.put("type_document_identification_id", 3);
                    objCustomer.put("municipality_id", listaDctoArr.get(xIndice).getIdCiudad());
                    
                    
                    //TIPO PERSONA
                    if ( listaDctoArr.get(xIndice).getTipoIdTercero().equalsIgnoreCase(xIdPersonaNatural) ) {

                        //
                    	objCustomer.put("type_regime_id", 2);
                        objCustomer.put("type_organization_id", xIdPersona_natural);
                        objCustomer.put("type_document_identification_id", 3);

                    } else {
                    	
                    	objCustomer.put("type_regime_id", 2);
                        objCustomer.put("type_organization_id", xIdPersona_juridica);
                        objCustomer.put("type_document_identification_id", 6);
                        objCustomer.put("dv", getDV(listaDctoArr.get(xIndice).getCC_Nit()));

                    }
                    
                    // Agrega al JSON general
                    objDcto.put("customer", objCustomer);
                    
                    
                    
                    objPayment_forms.put("payment_form_id",  xPayment_form_id);
                    objPayment_forms.put("payment_method_id", xPayment_method_id);
                    objPayment_forms.put("payment_due_date", fechaVctoCorta);
                    objPayment_forms.put("duration_measure", listaDctoArr.get(xIndice).getDiasPlazo());
                    
                    arrPayment_forms.put(objPayment_forms);


                    //Agrega al JSON general
                    objDcto.put("payment_form", arrPayment_forms);
                    
                    
                    //allowance_charges
                    objAllowance_charges.put("discount_id", xDiscount_id);
                    objAllowance_charges.put("charge_indicator", false);                                        
                    objAllowance_charges.put("allowance_charge_reason", "SALDO A FAVOR");
                    objAllowance_charges.put("amount", "0.00");
                    objAllowance_charges.put("base_amount", listaDctoArr.get(xIndice).getVrFactura());
                    

                    //
                    arrAllowance_charges.put(objAllowance_charges);
                    //Agrega al JSON general
                    objDcto.put("allowance_charges", arrAllowance_charges);
                    
                    
                    //legal_monetary_totals
                    objTotals = new org.json.JSONObject();
                    
                    objTotals.put("line_extension_amount", listaDctoArr.get(xIndice).getVrFactura());
                    objTotals.put("tax_exclusive_amount", "0.00");
                    objTotals.put("tax_inclusive_amount", listaDctoArr.get(xIndice).getVrFactura());                   
                    objTotals.put("payable_amount", listaDctoArr.get(xIndice).getVrFactura());
                    objTotals.put("allowance_total_amount", "0.00");
                    
                    //Agrega al JSON general
                    objDcto.put("legal_monetary_totals", objTotals);
                    
                    
                    
                    //invoice_lines
                    objInvoice_lines.put("unit_measure_id", 642);
                    objInvoice_lines.put("invoiced_quantity", "1.000000");
                    objInvoice_lines.put("line_extension_amount", listaDctoArr.get(xIndice).getVrFactura());
                    objInvoice_lines.put("free_of_charge_indicator", false);
                    objInvoice_lines.put("description", listaDctoArr.get(xIndice).getNombrePlu());
                    objInvoice_lines.put("code", IdPluSf0);
                    objInvoice_lines.put("seller_code", IdPluSf0);
                    objInvoice_lines.put("type_item_identification_id", 3);
                    objInvoice_lines.put("price_amount", listaDctoArr.get(xIndice).getVrFactura());
                    objInvoice_lines.put("base_quantity", "1.000000");
                    

                    arrInvoice_lines.put(objInvoice_lines);
                   


                }

            

            }//---------------------------- FIN DEL FOR QUE RECORRE  listaDctoArr --------------------------------------

            // afirma tiene dcto
            //objDcto.put("customer", objCustomer);
            objDcto.put("legal_monetary_totals", objTotals);
            objDcto.put("allowance_charges", arrAllowance_charges);           
            //objDcto.put("payment_forms", arrPayment_forms);
            objDcto.put("invoice_lines", arrInvoice_lines);

            // adicionar dcto --> array dcto
            //arrDcto.put(objDcto);
            //
            //System.out.println(arrDcto.toString());
            //System.out.println(objDcto.toString());
        } catch (Exception ex) {
        	
        	System.out.println("Fallò ingreso al Try");
        	ex.printStackTrace();
        }

        try {
            for (int count = 0; count < 5; count++) {
                Thread.sleep(100);
                System.out.println("En hilo, el recuento es " + count);
            }
        } catch (InterruptedException exc) {
            System.out.println(hilo.getName() + " interrumpudo.");
        } finally {

            //            
        	if (objDcto != null) {
        	    this.setJson(objDcto.toString());
        	    System.out.println(objDcto.toString());
        	} else {
        	    this.setJson(null);  // o "{}"
        	    System.out.println("No se generó JSON porque no se encontró información válida.");
        	}      

            //
            System.out.println("hilo terminado.");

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

    public String getNombreLocal() {
        return nombreLocal;
    }

    public void setNombreLocal(String nombreLocal) {
        this.nombreLocal = nombreLocal;
    }

    public String getID_spdID() {
        return ID_spdID;
    }

    public void setID_spdID(String ID_spdID) {
        this.ID_spdID = ID_spdID;
    }

    public int getSpdPIN() {
        return spdPIN;
    }

    public void setSpdPIN(int spdPIN) {
        this.spdPIN = spdPIN;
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
