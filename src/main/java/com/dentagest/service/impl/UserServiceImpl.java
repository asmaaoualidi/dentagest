package com.dentagest.service.impl;

import com.dentagest.domain.Cabinet;
import com.dentagest.domain.Medecin;
import com.dentagest.domain.Role;
import com.dentagest.domain.StatutCompte;
import com.dentagest.domain.TypeRole;
import com.dentagest.domain.User;
import com.dentagest.dto.cabinet.CabinetDto;
import com.dentagest.dto.utilisateur.RoleDto;
import com.dentagest.dto.utilisateur.UserCreateRequest;
import com.dentagest.dto.utilisateur.UserDto;
import com.dentagest.dto.utilisateur.UserUpdateRequest;
import com.dentagest.exceptions.ServiceException;
import com.dentagest.exceptions.ValidationException;
import com.dentagest.repository.api.CabinetRepo;
import com.dentagest.repository.api.JetonConnexionRepo;
import com.dentagest.repository.api.MedecinRepo;
import com.dentagest.repository.api.RoleRepo;
import com.dentagest.repository.api.UserRepo;
import com.dentagest.securite.ControleAcces;
import com.dentagest.securite.Droit;
import com.dentagest.securite.UtilisateurCourant;
import com.dentagest.service.api.PasswordEncoder;
import com.dentagest.service.api.UserFormValidator;
import com.dentagest.service.api.UserService;
import com.dentagest.service.transaction.JdbcTransactionManager;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Gestion des comptes, des rôles et du statut (BF-02, BF-03).
 * Chaque méthode commence par vérifier le droit (BF-04, CA-04).
 */
public class UserServiceImpl implements UserService {

    private final UserRepo userRepo;
    private final RoleRepo roleRepo;
    private final MedecinRepo medecinRepo;
    private final CabinetRepo cabinetRepo;
    private final UserFormValidator validator;
    private final PasswordEncoder passwordEncoder;
    private final ControleAcces controleAcces;
    private final JdbcTransactionManager transactions;
    private final JetonConnexionRepo jetonRepo;

    public UserServiceImpl(UserRepo userRepo, RoleRepo roleRepo, MedecinRepo medecinRepo,
                           CabinetRepo cabinetRepo, UserFormValidator validator,
                           PasswordEncoder passwordEncoder, ControleAcces controleAcces,
                           JdbcTransactionManager transactions, JetonConnexionRepo jetonRepo) {
        this.userRepo = userRepo;
        this.roleRepo = roleRepo;
        this.medecinRepo = medecinRepo;
        this.cabinetRepo = cabinetRepo;
        this.validator = validator;
        this.passwordEncoder = passwordEncoder;
        this.controleAcces = controleAcces;
        this.transactions = transactions;
        this.jetonRepo = jetonRepo;
    }

    @Override
    public List<UserDto> listerUtilisateurs() {
        controleAcces.verifierGestion(Droit.COMPTES);
        return versDtos(userRepo.findAll());
    }

    @Override
    public List<UserDto> rechercher(String motCle) {
        controleAcces.verifierGestion(Droit.COMPTES);
        if (ReglesSaisie.estVide(motCle)) {
            return versDtos(userRepo.findAll());
        }
        return versDtos(userRepo.rechercher(motCle));
    }

    @Override
    public UserDto trouverParId(Long idUser) {
        controleAcces.verifierGestion(Droit.COMPTES);
        return versDto(compteExistant(idUser));
    }

    @Override
    public UserDto creer(UserCreateRequest r) {
        controleAcces.verifierGestion(Droit.COMPTES);
        if (r == null) {
            throw new ValidationException("formulaire", "Le formulaire est vide.");
        }
        Role role = roleChoisi(r.idRole());
        Map<String, String> erreurs = validator.valider(r, role == null ? null : role.getNom());
        verifierUnicite(erreurs, r.login(), r.numeroOrdre(), role, null);
        verifierCabinet(erreurs, r.idCabinet());
        if (!erreurs.isEmpty()) {
            throw new ValidationException(erreurs);
        }

        // Un médecin est créé comme objet Medecin (héritage), les autres comme User.
        User compte;
        if (role.getNom() == TypeRole.MEDECIN) {
            Medecin medecin = new Medecin();
            medecin.setSpecialite(r.specialite().trim());
            medecin.setNumeroOrdre(r.numeroOrdre().trim());
            compte = medecin;
        } else {
            compte = new User();
        }
        compte.setNom(r.nom().trim());
        compte.setPrenom(r.prenom().trim());
        compte.setLogin(r.login().trim());
        compte.setMotDePasse(passwordEncoder.encoder(r.motDePasse())); // BNF-01 : jamais en clair
        compte.setTelephone(telephoneNettoye(r.telephone()));
        compte.setStatut(StatutCompte.ACTIF);
        compte.setRole(role);
        compte.setIdCabinet(cabinetSelonRole(role, r.idCabinet()));

        // Transaction : la ligne user et la ligne medecin sont créées ensemble ou pas du tout.
        User cree = transactions.executer(() -> {
            userRepo.save(compte);
            if (compte instanceof Medecin) {
                medecinRepo.save((Medecin) compte);
            }
            return compte;
        });
        return versDto(cree);
    }

    @Override
    public UserDto modifier(UserUpdateRequest r) {
        controleAcces.verifierGestion(Droit.COMPTES);
        Role role = roleChoisi(r == null ? null : r.idRole());
        Map<String, String> erreurs = validator.valider(r, role == null ? null : role.getNom());
        if (r != null && r.idUser() != null) {
            verifierUnicite(erreurs, r.login(), r.numeroOrdre(), role, r.idUser());
            verifierCabinet(erreurs, r.idCabinet());
        }
        if (!erreurs.isEmpty()) {
            throw new ValidationException(erreurs);
        }
        User existant = compteExistant(r.idUser());
        empecherAutoRetraitAdmin(existant, role);

        existant.setNom(r.nom().trim());
        existant.setPrenom(r.prenom().trim());
        existant.setLogin(r.login().trim());
        existant.setTelephone(telephoneNettoye(r.telephone()));
        existant.setRole(role);
        existant.setIdCabinet(cabinetSelonRole(role, r.idCabinet()));

        boolean etaitMedecin = medecinRepo.existsById(existant.getIdUser());
        boolean devientMedecin = role.getNom() == TypeRole.MEDECIN;

        transactions.executer(() -> {
            userRepo.update(existant);
            if (!ReglesSaisie.estVide(r.nouveauMotDePasse())) {
                userRepo.updateMotDePasse(existant.getIdUser(), passwordEncoder.encoder(r.nouveauMotDePasse()));
                // Mot de passe remplacé par l'administrateur : « Se souvenir de moi » est annulé
                // sur tous les postes de ce compte. L'utilisateur devra saisir le nouveau mot de passe.
                jetonRepo.deleteByUser(existant.getIdUser());
            }
            // Héritage User → Medecin : la ligne medecin suit le rôle choisi.
            if (devientMedecin) {
                Medecin medecin = new Medecin();
                medecin.setIdUser(existant.getIdUser());
                medecin.setSpecialite(r.specialite().trim());
                medecin.setNumeroOrdre(r.numeroOrdre().trim());
                if (etaitMedecin) {
                    medecinRepo.update(medecin);
                } else {
                    medecinRepo.save(medecin);
                }
            } else if (etaitMedecin) {
                medecinRepo.deleteById(existant.getIdUser());
            }
            return null;
        });
        return versDto(userRepo.findById(existant.getIdUser()));
    }

    @Override
    public UserDto desactiver(Long idUser) {
        controleAcces.verifierGestion(Droit.COMPTES);
        User compte = compteExistant(idUser);
        if (idUser.equals(UtilisateurCourant.getIdUser())) {
            throw new ServiceException("Vous ne pouvez pas désactiver votre propre compte.");
        }
        userRepo.updateStatut(idUser, StatutCompte.DESACTIVE);
        compte.setStatut(StatutCompte.DESACTIVE);
        return versDto(compte);
    }

    @Override
    public UserDto activer(Long idUser) {
        controleAcces.verifierGestion(Droit.COMPTES);
        User compte = compteExistant(idUser);
        userRepo.updateStatut(idUser, StatutCompte.ACTIF);
        compte.setStatut(StatutCompte.ACTIF);
        return versDto(compte);
    }

    @Override
    public List<RoleDto> listerRoles() {
        controleAcces.verifierGestion(Droit.COMPTES);
        List<RoleDto> roles = new ArrayList<>();
        for (Role role : roleRepo.findAll()) {
            roles.add(new RoleDto(role.getIdRole(), role.getNom(), role.getDescription()));
        }
        return roles;
    }

    @Override
    public List<CabinetDto> listerCabinets() {
        controleAcces.verifierGestion(Droit.COMPTES);
        List<CabinetDto> cabinets = new ArrayList<>();
        for (Cabinet c : cabinetRepo.findAll()) {
            cabinets.add(new CabinetDto(c.getIdCabinet(), c.getNom(), c.getAdresse(), c.getTelephone(),
                    c.getEmail(), c.getIce()));
        }
        return cabinets;
    }

    @Override
    public List<UserDto> listerComptesActifs() {
        // Pas de contrôle : sert à choisir l'utilisateur simulé (CA-02 : les comptes désactivés sont exclus).
        return versDtos(userRepo.findByStatut(StatutCompte.ACTIF));
    }

    @Override
    public List<UserDto> listerMedecinsActifs() {
        if (!UtilisateurCourant.estConnecte()) {
            throw new ServiceException("Aucune session ouverte.");
        }
        List<UserDto> medecins = new ArrayList<>();
        for (User user : userRepo.findByRole(TypeRole.MEDECIN)) {
            if (user.estActif()) {
                medecins.add(versDto(user));
            }
        }
        return medecins;
    }

    // ------------------------------------------------------------------ règles internes

    private Role roleChoisi(Long idRole) {
        if (idRole == null) {
            return null;
        }
        return roleRepo.findById(idRole);
    }

    /** Règles qui demandent la base : login unique (CA-02), rôle existant (CA-03), numéro d'ordre unique. */
    private void verifierUnicite(Map<String, String> erreurs, String login, String numeroOrdre,
                                 Role role, Long idExclu) {
        if (!erreurs.containsKey("login") && userRepo.existsByLogin(login.trim(), idExclu)) {
            erreurs.put("login", "Ce login est déjà utilisé par un autre compte.");
        }
        if (!erreurs.containsKey("role") && role == null) {
            erreurs.put("role", "Le rôle choisi n'existe pas.");
        }
        if (role != null && role.getNom() == TypeRole.MEDECIN && !erreurs.containsKey("numeroOrdre")
                && medecinRepo.existsByNumeroOrdre(numeroOrdre.trim(), idExclu)) {
            erreurs.put("numeroOrdre", "Ce numéro d'ordre est déjà attribué à un autre médecin.");
        }
    }

    /** Un administrateur ne peut pas se retirer à lui-même le rôle administrateur. */
    private void empecherAutoRetraitAdmin(User existant, Role nouveauRole) {
        boolean estMoi = existant.getIdUser().equals(UtilisateurCourant.getIdUser());
        if (estMoi && nouveauRole.getNom() != TypeRole.ADMINISTRATEUR) {
            throw new ServiceException("Vous ne pouvez pas retirer votre propre rôle d'administrateur.");
        }
    }

    private User compteExistant(Long idUser) {
        if (idUser == null) {
            throw new ServiceException("Aucun compte sélectionné.");
        }
        User user = userRepo.findById(idUser);
        if (user == null) {
            throw new ServiceException("Compte introuvable : " + idUser);
        }
        return user;
    }

    /** L'administrateur gère tous les cabinets : il n'est rattaché à aucun (cabinet_id vide). */
    private static Long cabinetSelonRole(Role role, Long idCabinet) {
        return role.getNom() == TypeRole.ADMINISTRATEUR ? null : idCabinet;
    }

    /** Le cabinet choisi doit exister (plusieurs cabinets possibles). */
    private void verifierCabinet(Map<String, String> erreurs, Long idCabinet) {
        if (!erreurs.containsKey("cabinet") && idCabinet != null && cabinetRepo.findById(idCabinet) == null) {
            erreurs.put("cabinet", "Le cabinet choisi n'existe pas.");
        }
    }

    private String telephoneNettoye(String telephone) {
        return ReglesSaisie.estVide(telephone) ? null : ReglesSaisie.sansEspaces(telephone.trim());
    }

    private List<UserDto> versDtos(List<User> users) {
        // Les noms des cabinets sont lus une seule fois, pas une fois par compte.
        Map<Long, String> nomsCabinets = nomsDesCabinets();
        List<UserDto> dtos = new ArrayList<>();
        for (User user : users) {
            dtos.add(versDto(user, nomsCabinets));
        }
        return dtos;
    }

    private Map<Long, String> nomsDesCabinets() {
        Map<Long, String> noms = new HashMap<>();
        for (Cabinet cabinet : cabinetRepo.findAll()) {
            noms.put(cabinet.getIdCabinet(), cabinet.getNom());
        }
        return noms;
    }

    private UserDto versDto(User user) {
        return versDto(user, nomsDesCabinets());
    }

    /** Conversion entité → DTO : le hash du mot de passe ne sort jamais du service. */
    private UserDto versDto(User user, Map<Long, String> nomsCabinets) {
        String specialite = null;
        String numeroOrdre = null;
        if (user instanceof Medecin) {
            Medecin medecin = (Medecin) user;
            specialite = medecin.getSpecialite();
            numeroOrdre = medecin.getNumeroOrdre();
        }
        return new UserDto(user.getIdUser(), user.getNom(), user.getPrenom(), user.getLogin(),
                user.getTelephone(), user.getStatut(), user.getRole().getIdRole(), user.getTypeRole(),
                user.getIdCabinet(), nomsCabinets.get(user.getIdCabinet()), specialite, numeroOrdre);
    }
}
