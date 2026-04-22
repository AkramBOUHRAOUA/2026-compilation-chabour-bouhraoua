package sa;

import lParser.analysis.DepthFirstAdapter;
import lParser.node.*;
import sa.*;
import util.Type;

public class Sc2sa extends DepthFirstAdapter {

    private SaNode returnValue;
    private Type returnType;
    private SaProg saRoot = null;

    public SaProg getRoot() {
        return this.saRoot;
    }

    @Override
    public void caseAProgProgramme(AProgProgramme node) {
        SaLDecVar variables = null;
        SaLDecFonc fonctions = null;

        if (node.getLdv() != null) {
            node.getLdv().apply(this);
            variables = (SaLDecVar) this.returnValue;
        }
        if (node.getLdf() != null) {
            node.getLdf().apply(this);
            fonctions = (SaLDecFonc) this.returnValue;
        }

        this.saRoot = new SaProg(variables, fonctions);
    }

    @Override
    public void caseAFonctionDf(AFonctionDf node) {
        Type typeRet = null;
        if (node.getOpttype() != null) {
            node.getOpttype().apply(this);
            typeRet = this.returnType;
        }

        String nom = node.getIdentif().getText();

        node.getParam().apply(this);
        SaLDecVar params = (SaLDecVar) this.returnValue;

        node.getVarloc().apply(this);
        SaLDecVar vars = (SaLDecVar) this.returnValue;

        node.getBi().apply(this);
        SaInst corps = (SaInst) this.returnValue;

        this.returnValue = new SaDecFonc(nom, typeRet, params, vars, corps);
    }

    @Override
    public void caseABoolType(ABoolType node) {
        this.returnType = Type.BOOL;
    }

    @Override
    public void caseAEntierType(AEntierType node) {
        this.returnType = Type.ENTIER;
    }

    @Override
    public void caseAEpsOpttype(AEpsOpttype node) {
        this.returnType = Type.NUL;
    }

    @Override
    public void caseASimpleVar(ASimpleVar node) {
        this.returnValue = new SaVarSimple(node.getIdentif().getText());
    }

    @Override
    public void caseATableauVar(ATableauVar node) {
        node.getExp().apply(this);
        SaExp indice = (SaExp) this.returnValue;
        this.returnValue = new SaVarIndicee(node.getIdentif().getText(), indice);
    }

    @Override
    public void caseASimpleDv(ASimpleDv node) {
        node.getType().apply(this);
        this.returnValue = new SaDecVarSimple(node.getIdentif().getText(), this.returnType);
    }

    @Override
    public void caseATableauDv(ATableauDv node) {
        node.getType().apply(this);
        int taille = Integer.parseInt(node.getNombre().getText());
        this.returnValue = new SaDecTab(node.getIdentif().getText(), this.returnType, taille);
    }

    @Override
    public void caseAListeLdv(AListeLdv node) {
        node.getDv().apply(this);
        SaDecVar tete = (SaDecVar) this.returnValue;
        node.getLdvprime().apply(this);
        SaLDecVar queue = (SaLDecVar) this.returnValue;
        this.returnValue = new SaLDecVar(tete, queue);
    }

    @Override
    public void caseAListeLdvprime(AListeLdvprime node) {
        node.getDv().apply(this);
        SaDecVar tete = (SaDecVar) this.returnValue;
        node.getLdvprime().apply(this);
        SaLDecVar queue = (SaLDecVar) this.returnValue;
        this.returnValue = new SaLDecVar(tete, queue);
    }

    @Override
    public void caseAListeLdf(AListeLdf node) {
        node.getDf().apply(this);
        SaDecFonc tete = (SaDecFonc) this.returnValue;
        node.getLdf().apply(this);
        SaLDecFonc queue = (SaLDecFonc) this.returnValue;
        this.returnValue = new SaLDecFonc(tete, queue);
    }

    @Override
    public void caseAListeLi(AListeLi node) {
        node.getI().apply(this);
        SaInst tete = (SaInst) this.returnValue;
        node.getLi().apply(this);
        SaLInst queue = (SaLInst) this.returnValue;
        this.returnValue = new SaLInst(tete, queue);
    }

    @Override
    public void caseAListeLe(AListeLe node) {
        node.getExp().apply(this);
        SaExp tete = (SaExp) this.returnValue;
        node.getLeprime().apply(this);
        SaLExp queue = (SaLExp) this.returnValue;
        this.returnValue = new SaLExp(tete, queue);
    }

    @Override
    public void caseAListeLeprime(AListeLeprime node) {
        node.getExp().apply(this);
        SaExp tete = (SaExp) this.returnValue;
        node.getLeprime().apply(this);
        SaLExp queue = (SaLExp) this.returnValue;
        this.returnValue = new SaLExp(tete, queue);
    }

    @Override
    public void caseAEpsLdv(AEpsLdv node) {
        this.returnValue = null;
    }

    @Override
    public void caseAEpsLdvprime(AEpsLdvprime node) {
        this.returnValue = null;
    }

    @Override
    public void caseAEpsLdf(AEpsLdf node) {
        this.returnValue = null;
    }

    @Override
    public void caseAEpsLi(AEpsLi node) {
        this.returnValue = null;
    }

    @Override
    public void caseAEpsLe(AEpsLe node) {
        this.returnValue = null;
    }

    @Override
    public void caseAEpsLeprime(AEpsLeprime node) {
        this.returnValue = null;
    }

    @Override
    public void caseAOuExp(AOuExp node) {
        node.getExp().apply(this);
        SaExp op1 = (SaExp) this.returnValue;
        node.getExpa().apply(this);
        SaExp op2 = (SaExp) this.returnValue;
        this.returnValue = new SaExpOr(op1, op2);
    }

    @Override
    public void caseAEtExpa(AEtExpa node) {
        node.getExpa().apply(this);
        SaExp op1 = (SaExp) this.returnValue;
        node.getExpb().apply(this);
        SaExp op2 = (SaExp) this.returnValue;
        this.returnValue = new SaExpAnd(op1, op2);
    }

    @Override
    public void caseAEgaleExpb(AEgaleExpb node) {
        node.getExpb().apply(this);
        SaExp op1 = (SaExp) this.returnValue;
        node.getExpc().apply(this);
        SaExp op2 = (SaExp) this.returnValue;
        this.returnValue = new SaExpEqual(op1, op2);
    }

    @Override
    public void caseAInfExpb(AInfExpb node) {
        node.getExpb().apply(this);
        SaExp op1 = (SaExp) this.returnValue;
        node.getExpc().apply(this);
        SaExp op2 = (SaExp) this.returnValue;
        this.returnValue = new SaExpInf(op1, op2);
    }

    @Override
    public void caseAPlusExpc(APlusExpc node) {
        node.getExpc().apply(this);
        SaExp op1 = (SaExp) this.returnValue;
        node.getExpd().apply(this);
        SaExp op2 = (SaExp) this.returnValue;
        this.returnValue = new SaExpAdd(op1, op2);
    }

    @Override
    public void caseAMoinsExpc(AMoinsExpc node) {
        node.getExpc().apply(this);
        SaExp op1 = (SaExp) this.returnValue;
        node.getExpd().apply(this);
        SaExp op2 = (SaExp) this.returnValue;
        this.returnValue = new SaExpSub(op1, op2);
    }

    @Override
    public void caseAFoisExpd(AFoisExpd node) {
        node.getExpd().apply(this);
        SaExp op1 = (SaExp) this.returnValue;
        node.getExpe().apply(this);
        SaExp op2 = (SaExp) this.returnValue;
        this.returnValue = new SaExpMult(op1, op2);
    }

    @Override
    public void caseADiviseExpd(ADiviseExpd node) {
        node.getExpd().apply(this);
        SaExp op1 = (SaExp) this.returnValue;
        node.getExpe().apply(this);
        SaExp op2 = (SaExp) this.returnValue;
        this.returnValue = new SaExpDiv(op1, op2);
    }

    @Override
    public void caseANotExpe(ANotExpe node) {
        node.getExpe().apply(this);
        this.returnValue = new SaExpNot((SaExp) this.returnValue);
    }

    @Override
    public void caseANombreExpf(ANombreExpf node) {
        int val = Integer.parseInt(node.getNombre().getText());
        this.returnValue = new SaExpInt(val);
    }

    @Override
    public void caseAVarExpf(AVarExpf node) {
        node.getVar().apply(this);
        this.returnValue = new SaExpVar((SaVar) this.returnValue);
    }

    @Override
    public void caseAVraiExpf(AVraiExpf node) {
        this.returnValue = new SaExpVrai();
    }

    @Override
    public void caseAFauxExpf(AFauxExpf node) {
        this.returnValue = new SaExpFaux();
    }

    @Override
    public void caseAAfExpf(AAfExpf node) {
        node.getAf().apply(this);
        SaAppel appel = (SaAppel) this.returnValue;
        this.returnValue = new SaExpAppel(appel);
    }

    @Override
    public void caseALireExpf(ALireExpf node) {
        this.returnValue = new SaExpLire();
    }

    @Override
    public void caseAAfAf(AAfAf node) {
        node.getLe().apply(this);
        SaLExp args = (SaLExp) this.returnValue;
        this.returnValue = new SaAppel(node.getIdentif().getText(), args);
    }

    @Override
    public void caseAAfpvI(AAfpvI node) {
        node.getAf().apply(this);
    }

    @Override
    public void caseALirepvI(ALirepvI node) {
        this.returnValue = new SaAppel("lire", null);
    }

    @Override
    public void caseABlocBi(ABlocBi node) {
        node.getLi().apply(this);
        this.returnValue = new SaInstBloc((SaLInst) this.returnValue);
    }

    @Override
    public void caseAVarI(AVarI node) {
        node.getVar().apply(this);
        SaVar var = (SaVar) this.returnValue;
        node.getExp().apply(this);
        SaExp exp = (SaExp) this.returnValue;
        this.returnValue = new SaInstAffect(var, exp);
    }

    @Override
    public void caseASiI(ASiI node) {
        node.getExp().apply(this);
        SaExp test = (SaExp) this.returnValue;
        node.getBi().apply(this);
        SaInst alors = (SaInst) this.returnValue;
        this.returnValue = new SaInstSi(test, alors, null);
    }

    @Override
    public void caseASinonI(ASinonI node) {
        node.getExp().apply(this);
        SaExp test = (SaExp) this.returnValue;
        node.getBiAlors().apply(this);
        SaInst alors = (SaInst) this.returnValue;
        node.getBiSinon().apply(this);
        SaInst sinon = (SaInst) this.returnValue;
        this.returnValue = new SaInstSi(test, alors, sinon);
    }

    @Override
    public void caseATantqueI(ATantqueI node) {
        node.getExp().apply(this);
        SaExp test = (SaExp) this.returnValue;
        node.getBi().apply(this);
        SaInst faire = (SaInst) this.returnValue;
        this.returnValue = new SaInstTantQue(test, faire);
    }

    @Override
    public void caseAEcrireI(AEcrireI node) {
        node.getExp().apply(this);
        SaExp exp = (SaExp) this.returnValue;
        this.returnValue = new SaInstEcriture(exp);
    }

    @Override
    public void caseARetourI(ARetourI node) {
        node.getExp().apply(this);
        SaExp exp = (SaExp) this.returnValue;
        this.returnValue = new SaInstRetour(exp);
    }
}