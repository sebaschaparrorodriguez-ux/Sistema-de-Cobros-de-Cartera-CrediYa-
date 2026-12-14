package com.crediya.ui;

/**
 * Menu principal del sistema. Desde aqui se entra a cada modulo.
 * Recibe los submenus ya creados por el constructor.
 */
public class MenuPrincipal extends MenuBase {

    private final MenuBase[] submenus;

    public MenuPrincipal(Consola consola, MenuBase... submenus) {
        super(consola);
        this.submenus = submenus;
    }

    @Override
    protected String getTitulo() {
        return "CREDIYA S.A.S. - SISTEMA DE COBROS";
    }

    // Las opciones son los titulos de cada submenu
    @Override
    protected String[] getOpciones() {
        String[] opciones = new String[submenus.length];
        for (int i = 0; i < submenus.length; i++) {
            opciones[i] = submenus[i].getTitulo();
        }
        return opciones;
    }

    // Abre el submenu que se escogio (POLIMORFISMO: todos son MenuBase)
    @Override
    protected void ejecutarOpcion(int opcion) {
        submenus[opcion - 1].mostrar();
    }

    @Override
    protected String getTextoSalida() {
        return "Salir";
    }

    @Override
    protected boolean pausarDespues() {
        return false;
    }
}
