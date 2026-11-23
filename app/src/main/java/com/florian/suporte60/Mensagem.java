package com.florian.suporte60;

import com.google.firebase.database.Exclude;
import com.google.firebase.database.ServerValue;

import java.util.HashMap;
import java.util.Map;

public class Mensagem {
    private String texto;
    private boolean enviadaPeloAtendente;
    private String urlAudio;
    private String duracaoAudio;
    private String remetente;
    private long timestamp;

    private String id;

    public Mensagem() {}

    public Mensagem(String texto, boolean enviadaPeloAtendente) {
        this.texto = texto;
        this.enviadaPeloAtendente = enviadaPeloAtendente;
        this.urlAudio = "";
        this.duracaoAudio = "";
    }

    public Mensagem(String texto, boolean enviadaPeloAtendente, String urlAudio, String duracaoAudio) {
        this.texto = texto;
        this.enviadaPeloAtendente = enviadaPeloAtendente;
        this.urlAudio = urlAudio;
        this.duracaoAudio = duracaoAudio;
    }

    public Mensagem(String texto, String remetente, long timestamp) {
        this.texto = texto;
        this.remetente = remetente;
        this.timestamp = timestamp;
        this.enviadaPeloAtendente = "ia".equals(remetente) || "atendente".equals(remetente);
    }


    @Exclude
    public Map<String, Object> paraGravacao() {
        Map<String, Object> dados = new HashMap<>();
        dados.put("texto", texto);
        dados.put("enviadaPeloAtendente", enviadaPeloAtendente);
        dados.put("urlAudio", urlAudio);
        dados.put("duracaoAudio", duracaoAudio);
        if (remetente != null) dados.put("remetente", remetente);
        dados.put("timestamp", ServerValue.TIMESTAMP);   // horário do servidor
        return dados;
    }

    /**
     * Grava a mensagem em dois lugares numa única operação atômica:
     *  - conversas/{uid}/{idMsg}: o que a tela mostra (é limpo no fim da sessão);
     *  - historico/{uid}/{idMsg}: arquivo permanente, que ninguém apaga.
     * Os dois caminhos recebem o mesmo mapa, então o horário do servidor é igual.
     * Exige a regra "historico" publicada em database.rules.json; sem ela a
     * operação inteira é recusada e a mensagem não é enviada.
     */
    @Exclude
    public com.google.android.gms.tasks.Task<Void> gravarComHistorico(String uid, String idMsg) {
        Map<String, Object> dados = paraGravacao();
        Map<String, Object> caminhos = new HashMap<>();
        caminhos.put("conversas/" + uid + "/" + idMsg, dados);
        caminhos.put("historico/" + uid + "/" + idMsg, dados);
        return com.google.firebase.database.FirebaseDatabase.getInstance()
                .getReference().updateChildren(caminhos);
    }

    @Exclude
    public String getId() {
        return id;
    }

    @Exclude
    public void setId(String id) {
        this.id = id;
    }

    public boolean isEnviadaPeloAtendente() {
        return enviadaPeloAtendente;
    }

    public void setEnviadaPeloAtendente(boolean enviadaPeloAtendente) {
        this.enviadaPeloAtendente = enviadaPeloAtendente;
    }

    public String getUrlAudio() {
        return urlAudio;
    }

    public void setUrlAudio(String urlAudio) {
        this.urlAudio = urlAudio;
    }

    public String getDuracaoAudio() {
        return duracaoAudio;
    }

    public void setDuracaoAudio(String duracaoAudio) {
        this.duracaoAudio = duracaoAudio;
    }

    public String getTexto() {
        return texto;
    }

    public void setTexto(String texto) {
        this.texto = texto;
    }

    public String getRemetente() {
        return remetente;
    }

    public void setRemetente(String remetente) {
        this.remetente = remetente;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }
}