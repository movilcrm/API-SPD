package com.ApiSPD.Service.dbaquamovil;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.ApiSPD.Projection.TercerosDTO;
import com.ApiSPD.Repository.dbaquamovil.TblTercerosRepo;

@Service
public class TblTercerosService {

	@Autowired
	TblTercerosRepo tblTercerosRepo;
	
	
	public String obtenerHistoricoConsumo(int idLocal, String idCliente){
		
		String consumo = tblTercerosRepo.obtenerHistoricoConsumo(idLocal, idCliente);		
		return consumo;
		
	}
	
	
	
}
