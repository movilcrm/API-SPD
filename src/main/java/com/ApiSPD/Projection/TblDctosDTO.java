package com.ApiSPD.Projection;

import java.sql.Timestamp;

public interface TblDctosDTO {

	Integer getIdLocal();
	Integer getIdTipoOrden();
	Integer getIdDcto();
	Integer getIdOrden();
	String getFechaDcto();
	Double getIndicador();
	String getIdCliente();
	Double getVrBase();
	Double getVrIva();
	Double getVrCostoMV();
	String getNombreTercero();
	String getIdDctoNitCC();
	Timestamp getFechaDctoNitCC();
	Integer getIdLocalCruce();
	Integer getIdTipoOrdenCruce();
	Integer getIdDctoCruce();
	Double getVrImpoconsumo();
	Double getVrFactura();
	String getFechaVcto();
	
	Double getVrDescuento();
	Double getVrRteFuente();
	Integer getIdDctoStr();
	String getNombreTipoNegocio();
	Double getIdTipoNegocio();
	String getAliasUsuario();
	String getNombreRuta();
	String getNombreEstrato();
	String getOBSERVACION();
	String getCC_Nit();
	
	Double getVrSaldo();
	Double getVrAbono();
	String getFechaAbono();
	String getNumeroMedidor();
	
	Double getVrVentaUnitario();
	
	String getObservacion();
	
	String getDireccionTercero();
	Integer getOrdenRuta();
	Double getVrPago();
	Integer getIdRuta();
	
	Double getIdVendedor();
	
	String getCufe();
	String getQr();
	
	Double getVrRteIca();
	Double getVrRteIva();
	
	Double getVrDsctoFcro();
	
	Integer getDiasMora();
	Integer getIdPlu();
	String getNombrePlu();
	
	String getNombreVendedor();
	String getFechaTx();
	
	Integer getIDUSUARIO();
	String getNombreUsuario();
	Integer getIdPeriodo();
	
	String getFechaConRecargo();
	String getTelefonoFijo();
	String getEmail();
	Integer getIdCiudad();
	Integer getDiasPlazo();
	Double getVrTipoNegativo();
	Double getVrBaseUnitarioSinIva();
	Double getVrVentaUnitarioSinIva();
	String getNombreTipoNegativo();
	void setJson(String json);
	
	Double getVrSubsidio();
	Integer getIdTipoNegativo();
	Integer getCANTIDAD();
	Double getPORCENTAJEIVA();
	Double getVrIvaUnitario();
	Double getPorcentajeRteFuente();
	Integer getTaxId_RteFuente();
	Double getPorcentajeRteIva();
	Integer getTaxId_RteIva();
	Integer getTaxId_Iva();
	Double getVrUnitarioRteFuente();
	Double getVrUnitarioRteIva();
	
	String getPrefijo();
	Integer getSignoConcepto();
	
	String getTipoIdTercero();
}
