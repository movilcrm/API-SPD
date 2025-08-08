package com.ApiSPD.Service.dbaquamovil;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.ApiSPD.Projection.TblDctosDTO;
import com.ApiSPD.Projection.TblDctosDTO2;
import com.ApiSPD.Repository.dbaquamovil.TblDctosRepo;

@Service
public class TblDctosService {
	
	@Autowired
	TblDctosRepo tblDctosRepo;

	public List<TblDctosDTO> listaDcto(int idLocal, int idPeriodo ){
		
		List<TblDctosDTO> listaDctos = tblDctosRepo.listaDcto(idLocal, idPeriodo);
		
		return listaDctos;
	}
	
	public List<TblDctosDTO2> listaDctoESP(int idLocal, int idPeriodo, int idDcto, Double xPorcentajeRteFuente, Double xPorcentajeRteIva ){
		
		List<TblDctosDTO2> lista = tblDctosRepo.listaDctoESP(idLocal, idPeriodo, idDcto, xPorcentajeRteFuente, xPorcentajeRteIva);
		
		return lista;
		
	}
	
	public List<TblDctosDTO> listaUnDcto(int idLocal, int IdTipoOrden, int Indicador, int idDcto ){
		
		List<TblDctosDTO> unDcto = tblDctosRepo.listaUnDcto(idLocal, IdTipoOrden, Indicador, idDcto);
		
		return unDcto;
	}
	
	public List<TblDctosDTO> listaUnDctoFCH(int idLocal, int IdTipoOrden, int idDcto, int Indicador){
		
		List<TblDctosDTO> lista = tblDctosRepo.listaUnDctoFCH(idLocal, IdTipoOrden, idDcto, Indicador);
		
		return lista;
		
	}
	
	public List<TblDctosDTO> listaNotaFCH(int idLocal, int IdTipoOrden, int idPeriodo, int idDcto){
		
		List<TblDctosDTO> lista = tblDctosRepo.listaNotaFCH(idLocal, IdTipoOrden, idPeriodo, idDcto);
		
		return lista;
		
		
	}
	
	
	public List<TblDctosDTO> listaDctoNC(int idLocal, int idPeriodo){
		
		List<TblDctosDTO> lista = tblDctosRepo.listaDctoNC(idLocal, idPeriodo);
		
		return lista;
		
	}
	
	
}
