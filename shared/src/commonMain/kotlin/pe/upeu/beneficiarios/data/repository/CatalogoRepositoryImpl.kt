package pe.upeu.beneficiarios.data.repository

import io.ktor.client.HttpClient
import pe.upeu.beneficiarios.domain.model.Facultad
import pe.upeu.beneficiarios.domain.model.Proyecto
import pe.upeu.beneficiarios.domain.model.TallerAsignado
import pe.upeu.beneficiarios.domain.repository.AdminRepository
import pe.upeu.beneficiarios.domain.repository.AlmacenSeguro
import pe.upeu.beneficiarios.domain.repository.CatalogoRepository

class CatalogoRepositoryImpl(
    private val client: HttpClient,
    private val almacenSeguro: AlmacenSeguro,
    private val adminRepository: AdminRepository
) : CatalogoRepository {

    override suspend fun listarTalleres(proyectoId: Long?, facultadId: Long?): Result<List<TallerAsignado>> {
        return adminRepository.listarTalleres(proyectoId, facultadId)
    }

    override suspend fun listarFacultades(): Result<List<Facultad>> {
        return adminRepository.listarFacultades()
    }

    override suspend fun listarProyectos(facultadId: Long?): Result<List<Proyecto>> {
        return adminRepository.listarProyectos(facultadId)
    }
}
