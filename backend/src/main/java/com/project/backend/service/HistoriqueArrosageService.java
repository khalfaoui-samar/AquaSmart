package com.project.backend.service;

import com.project.backend.entites.HistoriqueArrosage;
import com.project.backend.entites.SystemeArrosage;
import com.project.backend.repository.HistoriqueArrosageRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

@Service
public class HistoriqueArrosageService {

    private final HistoriqueArrosageRepository historiqueArrosageRepository;

    @Autowired
    public HistoriqueArrosageService(HistoriqueArrosageRepository historiqueArrosageRepository) {
        this.historiqueArrosageRepository = historiqueArrosageRepository;
    }

    public void enregistrerArrosage(SystemeArrosage systemeArrosage, int duree, float volume) {
        HistoriqueArrosage h = new HistoriqueArrosage();
        h.setSystemeArrosage(systemeArrosage);
        h.setDateArrosage(new Date());
        h.setDuree(duree);
        h.setVolume(volume);
        h.setStatut("TERMINE");
        historiqueArrosageRepository.save(h);
    }

    public void enregistrerArrosage(SystemeArrosage systemeArrosage, int duree, float volume, String statut) {
        HistoriqueArrosage h = new HistoriqueArrosage();
        h.setSystemeArrosage(systemeArrosage);
        h.setDateArrosage(new Date());
        h.setDuree(duree);
        h.setVolume(volume);
        h.setStatut(statut);
        historiqueArrosageRepository.save(h);
    }

    public List<HistoriqueArrosage> getHistorique() {
        return historiqueArrosageRepository.findAll();
    }

    public List<HistoriqueArrosage> getHistoriqueParPeriode(long debut, long fin) {
        return historiqueArrosageRepository.findByDateArrosageBetween(new Date(debut), new Date(fin));
    }
}
