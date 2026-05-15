package com.calzadosdlopez.calzados_api.application.service;

import com.calzadosdlopez.calzados_api.domain.entity.Usuario;
import java.util.List;

public interface IUsuarioService {
    List<Usuario> listarTodos();
    void eliminar(Integer id);
    void actualizarPassword(Integer id, String nuevaPassword);
    void cambiarEstado(Integer id, boolean habilitado);
}