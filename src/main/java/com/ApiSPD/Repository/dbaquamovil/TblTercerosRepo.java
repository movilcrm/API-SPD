package com.ApiSPD.Repository.dbaquamovil;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.ApiSPD.Model.dbaquamovil.TblTerceros;
import com.ApiSPD.Projection.TercerosDTO;

@Repository
public interface TblTercerosRepo extends JpaRepository<TblTerceros, Integer> {
	
	@Query(value = "   SELECT historiaConsumo               "          
			+ "   FROM bdaquamovil.dbo.tblTerceros     "          
			+ "   where idlocal = ?1                    "          
			+ "   and idTipoTercero=1                  "          
			+ "    and idcliente = ?2                ",
			nativeQuery = true)
	String obtenerHistoricoConsumo(int idLocal, String idCliente);

}
