package com.dentagest.service.api;

import com.dentagest.dto.cabinet.CabinetDto;
import com.dentagest.dto.utilisateur.RoleDto;
import com.dentagest.dto.utilisateur.UserCreateRequest;
import com.dentagest.dto.utilisateur.UserDto;
import com.dentagest.dto.utilisateur.UserUpdateRequest;
import java.util.List;

/**
 * Cas d'utilisation « Gérer les utilisateurs et les rôles » (BF-02, BF-03).
 * Réservé à l'administrateur (Droit.COMPTES), sauf mention contraire.
 */
public interface UserService {

    List<UserDto> listerUtilisateurs();

    /** Recherche par nom, prénom ou login. */
    List<UserDto> rechercher(String motCle);

    UserDto trouverParId(Long idUser);

    /** Crée un compte actif avec un mot de passe haché. Login unique (CA-02), un seul rôle (CA-03). */
    UserDto creer(UserCreateRequest request);

    /** Modifie le compte. Un changement de rôle s'applique à la session suivante (CA-03). */
    UserDto modifier(UserUpdateRequest request);

    /** Le compte ne pourra plus ouvrir de session (CA-02). */
    UserDto desactiver(Long idUser);

    UserDto activer(Long idUser);

    List<RoleDto> listerRoles();

    /** Cabinets proposés dans la liste déroulante du formulaire utilisateur. */
    List<CabinetDto> listerCabinets();

    /**
     * Comptes actifs proposés dans la fenêtre de simulation de session.
     * Pas de contrôle de droits : cette méthode remplace l'écran de connexion (BF-01 hors périmètre).
     */
    List<UserDto> listerComptesActifs();

    /**
     * Médecins actifs, pour choisir un médecin traitant (BF-09, module de Mohamed).
     * Accessible à tout utilisateur connecté.
     */
    List<UserDto> listerMedecinsActifs();
}
