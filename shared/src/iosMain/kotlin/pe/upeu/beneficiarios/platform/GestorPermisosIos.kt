package pe.upeu.beneficiarios.platform

import pe.upeu.beneficiarios.domain.permiso.EstadoPermiso
import pe.upeu.beneficiarios.domain.permiso.GestorPermisos
import pe.upeu.beneficiarios.domain.permiso.Permiso

class GestorPermisosIos : GestorPermisos {
    override suspend fun estado(p: Permiso): EstadoPermiso = EstadoPermiso.Concedido
    override suspend fun solicitar(p: Permiso): EstadoPermiso = EstadoPermiso.Concedido
    override fun abrirAjustes() {}
}
