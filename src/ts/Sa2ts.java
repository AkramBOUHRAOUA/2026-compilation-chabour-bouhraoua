package ts;

import sa.*;
import util.Error;

public class Sa2ts extends SaDepthFirstVisitor<Void> {
    enum Context {
        LOCAL,
        GLOBAL,
        PARAM
    }

    private Ts tableGlobale;
    private Ts tableLocaleCourante;
    private Context context;

    public Ts getTableGlobale() {
        return this.tableGlobale;
    }

    public Sa2ts() {
        tableGlobale = new Ts();
        tableLocaleCourante = null;
        context = Context.GLOBAL;
    }

    public Sa2ts(SaNode root) {
        tableGlobale = new Ts();
        tableLocaleCourante = null;
        context = Context.GLOBAL;
        try {
            root.accept(this);
            if (tableGlobale.getFct("main") == null)
                throw new ErrorException(Error.TS, "la fonction main n'est pas définie");
        } catch (ErrorException e) {
            System.err.print("ERREUR TABLE DES SYMBOLES : ");
            System.err.println(e.getMessage());
            System.exit(e.getCode());
        } catch (Exception e) {
        }
    }

    public void defaultIn(SaNode node) {

    }

    public void defaultOut(SaNode node) {

    }

    @Override
    public Void visit(SaDecVar node) throws Exception {
        defaultIn(node);
        Ts table = (tableLocaleCourante != null) ? tableLocaleCourante : tableGlobale;
        TsItemVar item = rechercheDeclarative(node.getNom());
        if (item == null || item.portee != table)
            if (context == Context.PARAM)
                node.setTsItem(table.addParam(node.getNom(), node.getType()));
            else
                node.setTsItem(table.addVar(node.getNom(), node.getType()));
        else
            throw new ErrorException(Error.TS, "il existe déjà une variable " + node.getNom());
        defaultOut(node);
        return null;
    }

    public TsItemVar rechercheDeclarative(String nom) {
        Ts table = (tableLocaleCourante != null) ? tableLocaleCourante : tableGlobale;
        if (table.variables.containsKey(nom))
            return table.variables.get(nom);
        return null;
    }

    @Override
    public Void visit(SaDecTab node) throws Exception {
        Ts table = (context == Context.GLOBAL) ? tableGlobale : tableLocaleCourante;

        if (table.variables.containsKey(node.getNom())) {
            throw new ErrorException(Error.TS,
                    " Le tableau '" + node.getNom() + "' est deja declare");
        }

        TsItemVarTab itemTab = new TsItemVarTab(node.getNom(), node.getType(), node.getTaille());
        itemTab.portee = table;
        itemTab.adresse = table.getAdrVarCourante();
        table.variables.put(node.getNom(), itemTab);
        node.tsItem = itemTab;

        return null;
    }

    @Override
    public Void visit(SaDecFonc node) throws Exception {
        if (tableGlobale.fonctions.containsKey(node.getNom())) {
            throw new ErrorException(Error.TS,
                    " La fonction '" + node.getNom() + "' est deja declaree");
        }

        int nbArgs = (node.getParametres() != null) ? node.getParametres().length() : 0;

        tableLocaleCourante = new Ts();

        TsItemFct fctItem = new TsItemFct(node.getNom(), node.getTypeRetour(), nbArgs, tableLocaleCourante, node);
        tableGlobale.fonctions.put(node.getNom(), fctItem);
        node.tsItem = fctItem;

        context = Context.PARAM;
        if (node.getParametres() != null) {
            node.getParametres().accept(this);
        }

        context = Context.LOCAL;
        if (node.getVariable() != null) {
            node.getVariable().accept(this);
        }

        if (node.getCorps() != null) {
            node.getCorps().accept(this);
        }

        tableLocaleCourante = null;
        context = Context.GLOBAL;

        return null;
    }

    @Override
    public Void visit(SaVarSimple node) throws Exception {
        TsItemVar item = null;

        if (tableLocaleCourante != null && tableLocaleCourante.variables.containsKey(node.getNom())) {
            item = tableLocaleCourante.variables.get(node.getNom());
        } else if (tableGlobale.variables.containsKey(node.getNom())) {
            item = tableGlobale.variables.get(node.getNom());
        } else {
            throw new ErrorException(Error.TS,
                    " La variable '" + node.getNom() + "' n'est pas declaree");
        }

        node.tsItem = (TsItemVarSimple) item;
        return null;
    }

    @Override
    public Void visit(SaVarIndicee node) throws Exception {
        TsItemVar item = null;

        if (tableLocaleCourante != null && tableLocaleCourante.variables.containsKey(node.getNom())) {
            item = tableLocaleCourante.variables.get(node.getNom());
        } else if (tableGlobale.variables.containsKey(node.getNom())) {
            item = tableGlobale.variables.get(node.getNom());
        } else {
            throw new ErrorException(Error.TS,
                    " Le tableau '" + node.getNom() + "' n'est pas declare");
        }

        node.tsItem = item;

        if (node.getIndice() != null) {
            node.getIndice().accept(this);
        }

        return null;
    }

    @Override
    public Void visit(SaAppel node) throws Exception {
        TsItemFct item = tableGlobale.fonctions.get(node.getNom());

        if (item == null && !node.getNom().equals("lire") && !node.getNom().equals("ecrire")) {
            throw new ErrorException(Error.TS,
                    " La fonction '" + node.getNom() + "' n'est pas declaree");
        }

        if (item != null) {
            int argsPasses = (node.getArguments() != null) ? node.getArguments().length() : 0;
            if (item.getNbArgs() != argsPasses) {
                throw new ErrorException(Error.TS,
                        " L'appel a la fonction '" + node.getNom() + "' attend "
                                + item.getNbArgs() + " arguments mais " + argsPasses + " ont ete fournis");
            }
            node.tsItem = item;
        }

        if (node.getArguments() != null) {
            node.getArguments().accept(this);
        }

        return null;
    }
}