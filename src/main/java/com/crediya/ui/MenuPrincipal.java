package com.crediya.ui;

/**
 * Menu principal del sistema. Desde aqui se entra a cada modulo.
 *
 * POR QUE EXISTE:
 *   Es la primera pantalla que ve el usuario y la que lo lleva a los cinco
 *   modulos (empleados, clientes, prestamos, pagos y reportes).
 *
 * COMO FUNCIONA:
 *   Recibe los submenus ya creados (desde App) y los guarda como MenuBase.
 *   Las opciones que muestra son los titulos de esos submenus, asi que si se
 *   agrega un modulo nuevo solo hay que pasarlo en App, sin tocar esta clase.
 *   Al escoger una opcion llama mostrar() del submenu (POLIMORFISMO: no sabe
 *   cual menu es, solo que es un MenuBase).
 */
public class MenuPrincipal extends MenuBase {

    private final MenuBase[] submenus;

    /**
     * @param consola  consola compartida
     * @param submenus menus de cada modulo, en el orden en que se muestran
     *                 (MenuBase... permite pasar cuantos se quiera separados por coma)
     */
    public MenuPrincipal(Consola consola, MenuBase... submenus) {
        super(consola);
        this.submenus = submenus;
    }

    @Override
    protected String getTitulo() {
        return "CREDIYA S.A.S. - SISTEMA DE COBROS";
    }

    /** Las opciones son los titulos de cada submenu. */
    @Override
    protected String[] getOpciones() {
        String[] opciones = new String[submenus.length];
        for (int i = 0; i < submenus.length; i++) {
            opciones[i] = submenus[i].getTitulo();
        }
        return opciones;
    }

    /**
     * Abre el submenu escogido.
     * Se resta 1 porque las opciones empiezan en 1 y el arreglo en 0.
     */
    @Override
    protected void ejecutarOpcion(int opcion) {
        submenus[opcion - 1].mostrar();
    }

    /** En el menu principal la opcion 0 es "Salir" y no "Volver". */
    @Override
    protected String getTextoSalida() {
        return "Salir";
    }

    /**
     * No hace pausa al volver de un submenu.
     * Por que: el submenu ya hizo su propia pausa; otra seria molesta.
     */
    @Override
    protected boolean pausarDespues() {
        return false;
    }
}
