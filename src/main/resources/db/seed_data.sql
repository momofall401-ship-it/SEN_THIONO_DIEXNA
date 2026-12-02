-- =====================================================================
-- JEU DE DONNÉES INITIAL (SEED DATA) — SEN THIOONO DIEXNA
-- 22 démarches administratives officielles organisées en 5 catégories
-- =====================================================================

USE `sen_thioono_diexna`;

-- 1. ADMINISTRATIONS
INSERT INTO `administration` (`id`, `nom`, `description`, `adresse`, `telephone`, `email`, `site_web`) VALUES
(1, 'Ministère de la Justice', 'Gestion des juridictions, des registres judiciaires, du RCCM et des actes de nationalité.', 'Avenue Jean Jaurès x Rue Le Dantec, Dakar', '+221 33 823 10 50', 'contact@justice.sec.gouv.sn', 'https://www.justice.gouv.sn'),
(2, 'Ministère de l\'Intérieur', 'Sécurité publique, délivrance des passeports, CNI et certificats de police.', 'Place Washington, Dakar', '+221 33 889 91 00', 'contact@interieur.sec.gouv.sn', 'https://interieur.sec.gouv.sn'),
(3, 'Ministère des Infrastructures et des Transports', 'Régulation des transports terrestres, permis de conduire, cartes grises et visites techniques.', 'Diamniadio, Sphère Ministérielle Habib Thiam', '+221 33 879 20 00', 'transports@mitt.gouv.sn', 'https://transports.gouv.sn'),
(4, 'Mairie de la Ville de Dakar', 'Gestion des centres d\'état civil, légalisations et services municipaux de proximité.', 'Hôtel de Ville de Dakar, Boulevard Djily Mbaye', '+221 33 849 05 55', 'contact@villededakar.sn', 'https://villededakar.sn'),
(5, 'Ministère du Commerce et des PME / APIX', 'Accompagnement des entreprises, délivrance du NINEA et cartes de commerçant.', 'Immeuble Fahd, Boulevard Djily Mbaye, Dakar', '+221 33 849 05 50', 'guichet@apix.sn', 'https://creationdentreprise.sn'),
(6, 'Ministère de l\'Urbanisme, du Logement et de l\'Hygiène Publique', 'Délivrance des permis de construire et certificats d\'urbanisme.', 'Diamniadio, Sphère Ministérielle Ousmane Tanor Dieng', '+221 33 889 45 00', 'urbanisme@mulhp.gouv.sn', 'https://urbanisme.gouv.sn'),
(7, 'Direction Générale des Impôts et des Domaines (DGID)', 'Gestion du foncier, immatriculation des terres et titres fonciers.', '31 Rue de Thiong, Dakar', '+221 33 889 20 02', 'contact@dgid.sn', 'https://www.impotsetdomaines.gouv.sn');

-- 2. SERVICES ADMINISTRATIFS
INSERT INTO `service_administratif` (`id`, `nom`, `description`, `telephone`, `email`, `id_administration`) VALUES
(1, 'Greffe du Tribunal d\'Instance de Dakar', 'Délivrance des extraits de casier judiciaire et certificats de nationalité.', '+221 33 821 12 45', 'tribunal.dakar@justice.sn', 1),
(2, 'Direction de la Police de l\'Air et des Frontières (DPAF)', 'Service d\'enrôlement et de délivrance des passeports biométriques.', '+221 33 869 30 00', 'dpaf.passeport@interieur.sn', 2),
(3, 'Direction de l\'Automatisation des Fichiers (DAF)', 'Production et distribution de la Carte Nationale d\'Identité CEDEAO.', '+221 33 864 80 00', 'daf@interieur.sn', 2),
(4, 'Division Régionale des Transports Terrestres', 'Examens et délivrance des permis de conduire, cartes grises et mutations.', '+221 33 832 54 10', 'transports.dakar@transports.sn', 3),
(5, 'Centre Principal d\'État Civil de Dakar', 'Enregistrement des naissances, mariages, décès, certificats et légalisations.', '+221 33 822 41 90', 'etatcivil@villededakar.sn', 4),
(6, 'Commissariat de Police d\'Arrondissement', 'Délivrance des certificats de résidence et de bonne vie et mœurs.', '+221 33 823 25 25', 'commissariat.plateau@interieur.sn', 2),
(7, 'Agence Nationale de la Statistique et de la Démographie (ANSD)', 'Immatriculation et attribution du Numéro d\'Identification Nationale des Entreprises (NINEA).', '+221 33 869 21 39', 'ninea@ansd.sn', 5),
(8, 'Direction du Commerce Intérieur', 'Délivrance et renouvellement des cartes d\'import-export et de commerçant.', '+221 33 822 45 60', 'commerce.interieur@commerce.gouv.sn', 5),
(9, 'Guichet Unique de Création d\'Entreprise (APIX)', 'Formalisation rapide d\'entreprises individuelles, SARL et SA.', '+221 33 849 05 55', 'bce@apix.sn', 5),
(10, 'Greffe du Tribunal de Commerce Hors Classe de Dakar', 'Immatriculation et inscriptions modificatives au Registre du Commerce (RCCM).', '+221 33 889 62 00', 'greffe.rccm@justice.sn', 1),
(11, 'Direction de l\'Urbanisme et de l\'Architecture (DUA)', 'Instruction des demandes de permis de construire et certificats d\'urbanisme.', '+221 33 849 32 10', 'dua@urbanisme.gouv.sn', 6),
(12, 'Bureau de la Conservation Foncière (DGID)', 'Immatriculation foncière et délivrance des titres fonciers.', '+221 33 889 21 40', 'conservation.fonciere@dgid.sn', 7),
(13, 'Centre de Contrôle Technique des Véhicules Automobiles (CCTVA)', 'Inspection mécanique et délivrance du certificat de visite technique.', '+221 33 832 18 90', 'controle@cctva.sn', 3);

-- 3. UTILISATEURS (Mots de passe hachés avec BCrypt)
-- admin@senthioono.sn / Admin@2026
-- responsable.dpaf@senthioono.sn / Pass@2026
-- agent.dpaf@senthioono.sn / Agent@2026
-- agent.justice@senthioono.sn / Agent@2026
-- agent.daf@senthioono.sn / Agent@2026
-- citoyen@gmail.com / Citoyen@2026
-- citoyen2@gmail.com / Citoyen@2026
INSERT INTO `utilisateur` (`id`, `nom`, `prenom`, `email`, `telephone`, `mot_de_passe_hash`, `role`, `statut_compte`, `id_service`, `numero_identification`) VALUES
(1, 'Diop', 'Amadou', 'admin@senthioono.sn', '+221 77 100 20 30', '$2a$10$Lj34TbC.0JcAicskX9m6IOQuQTbWYJZ1bdm8rBp7rq1M4VQaPPm62', 'ADMIN', 'ACTIF', NULL, 'ADM-2026-001'),
(2, 'Ndiaye', 'Fatou', 'responsable.dpaf@senthioono.sn', '+221 77 200 30 40', '$2a$10$0hBqNnewyivky.8XVSBCZu7ZwpQUNQOTBZGwyizLKNmYJZasd7YEy', 'RESPONSABLE', 'ACTIF', 2, 'RES-2026-001'),
(3, 'Fall', 'Moussa', 'agent.dpaf@senthioono.sn', '+221 78 300 40 50', '$2a$10$x979zkjGAJwuWPGELtm/3O84CCvHZAnirVR.0VAvuKHpouYXyi3Hy', 'AGENT', 'ACTIF', 2, 'DPAF-2026-001'),
(4, 'Sow', 'Aïssatou', 'agent.justice@senthioono.sn', '+221 76 400 50 60', '$2a$10$x979zkjGAJwuWPGELtm/3O84CCvHZAnirVR.0VAvuKHpouYXyi3Hy', 'AGENT', 'ACTIF', 1, 'JUS-2026-001'),
(5, 'Ba', 'Ousmane', 'citoyen@gmail.com', '+221 77 555 12 34', '$2a$10$ptnNV49/qwUZ1oh6rg9lTe0KtMedLo4Vnnb.d8QUa0cMiRk/0IgTu', 'CITOYEN', 'ACTIF', NULL, NULL),
(6, 'Sarr', 'Ibrahima', 'agent.daf@senthioono.sn', '+221 77 450 60 70', '$2a$10$x979zkjGAJwuWPGELtm/3O84CCvHZAnirVR.0VAvuKHpouYXyi3Hy', 'AGENT', 'ACTIF', 3, 'DAF-2026-001'),
(7, 'Diallo', 'Mariama', 'citoyen2@gmail.com', '+221 77 666 77 88', '$2a$10$ptnNV49/qwUZ1oh6rg9lTe0KtMedLo4Vnnb.d8QUa0cMiRk/0IgTu', 'CITOYEN', 'ACTIF', NULL, NULL);

-- 3bis. HABILITATIONS (Numéros d'identification uniques pour comptes Agent DAF & Admin/Responsable)
INSERT INTO `habilitation_agent` (`id`, `numero_identification`, `role_attribue`, `id_service`, `est_utilise`, `id_utilisateur`) VALUES
(1, 'ADM-2026-001', 'ADMIN', NULL, 1, 1),
(2, 'RES-2026-001', 'RESPONSABLE', 2, 1, 2),
(3, 'DPAF-2026-001', 'AGENT', 2, 1, 3),
(4, 'JUS-2026-001', 'AGENT', 1, 1, 4),
(5, 'DAF-2026-001', 'AGENT', 3, 1, 6),
(6, 'DAF-2026-002', 'AGENT', 3, 0, NULL),
(7, 'DAF-2026-003', 'AGENT', 3, 0, NULL),
(8, 'RES-2026-002', 'RESPONSABLE', 3, 0, NULL),
(9, 'ADM-2026-002', 'ADMIN', NULL, 0, NULL);

-- 4. PIÈCES REQUISES
INSERT INTO `piece` (`id`, `nom`, `description`, `formats_acceptes`) VALUES
(1, 'Copie littérale d\'acte de naissance', 'Datant de moins de trois (3) mois, délivrée par le centre d\'état civil de naissance.', 'PDF, JPG, PNG'),
(2, 'Carte Nationale d\'Identité Biométrique CEDEAO', 'Copie recto-verso lisible de la carte d\'identité en cours de validité.', 'PDF, JPG, PNG'),
(3, 'Certificat de nationalité sénégalaise', 'Délivré par le tribunal d\'instance compétent.', 'PDF, JPG'),
(4, 'Quittance de paiement des droits de timbre', 'Reçu de paiement délivré par le Trésor Public ou la plateforme habilitée.', 'PDF, JPG'),
(5, 'Photos d\'identité couleur récentes', 'Format 4x4 ou 3.5x4.5 sur fond blanc neutre, visage découvert.', 'JPG, PNG'),
(6, 'Certificat de résidence', 'Délivré par le commissariat de police, la gendarmerie ou le délégué de quartier.', 'PDF, JPG'),
(7, 'Certificat médical d\'aptitude', 'Établi par un médecin agréé.', 'PDF, JPG'),
(8, 'Ancien titre ou document à renouveler', 'Ancien passeport, CNI ou document expiré (le cas échéant).', 'PDF, JPG'),
(9, 'Justificatif de domicile (facture eau/électricité ou bail)', 'Facture SENELEC / SEN\'EAU ou contrat de location attestant l\'adresse.', 'PDF, JPG'),
(10, 'Demande manuscrite adressée au service compétent', 'Lettre signée précisant l\'objet de la demande et les coordonnées.', 'PDF, JPG'),
(11, 'Livret de famille ou référence de registre d\'état civil', 'Volet ou référence du registre d\'état civil (année et numéro d\'acte).', 'PDF, JPG'),
(12, 'Certificat de genre de mort / Constat médical de décès', 'Document médical officiel constatant le décès.', 'PDF, JPG'),
(13, 'Document original à légaliser', 'Acte ou lettre comportant la signature manuscrite à certifier.', 'PDF, JPG'),
(14, 'Statuts de la société signés et enregistrés', 'Acte constitutif (pour SARL, SA, SAS, GIE).', 'PDF'),
(15, 'Attestation de dépôt de capital / Déclaration sur l\'honneur', 'Justificatif bancaire ou notarié du capital social.', 'PDF, JPG'),
(16, 'Titre de propriété ou Bail / Délibération foncière', 'Titre foncier, bail ou acte d\'attribution de la parcelle.', 'PDF, JPG'),
(17, 'Plans architecturaux et plan de situation visés', 'Jeu de plans (masse, niveaux, façades, coupe) dressé par un architecte agréé.', 'PDF'),
(18, 'Certificat de mise à la consommation / Dédouanement (Douanes)', 'Certificat modèle 1 ou déclaration en douane pour véhicule neuf/importé.', 'PDF, JPG'),
(19, 'Certificat de visite technique en cours de validité', 'Procès-verbal de contrôle technique délivré par un centre agréé.', 'PDF, JPG'),
(20, 'Acte de vente légalisé et Carte grise originale', 'Contrat de cession signé des deux parties et certificat d\'immatriculation existant.', 'PDF, JPG');

-- 5. LES 22 DÉMARCHES ADMINISTRATIVES EN 5 CATÉGORIES
INSERT INTO `demarche` (`id`, `titre`, `categorie`, `description`, `conditions`, `delai_estime`, `frais_indicatifs`, `id_service`, `statut_publication`) VALUES
-- Catégorie 1 : Identité et documents personnels (5 démarches)
(1, 'Extrait de casier judiciaire', 'Identité et documents personnels',
 'Le bulletin n°3 du casier judiciaire atteste de l\'absence ou de l\'existence de condamnations pénales. Il est exigé pour les concours, emplois, dossiers administratifs ou demandes de visa.',
 'Être né au Sénégal (demande au tribunal du lieu de naissance) ou résider au Sénégal (tribunal compétent selon la naissance).',
 '24 à 48 heures', '500 FCFA (timbre fiscal)', 1, 'PUBLIEE'),

(2, 'Passeport biométrique', 'Identité et documents personnels',
 'Document de voyage officiel délivré aux citoyens sénégalais permettant de voyager à l\'international. Sa durée de validité est de 5 ans.',
 'Être de nationalité sénégalaise. Présence physique obligatoire lors de l\'enrôlement biométrique (empreintes digitales et photo).',
 '5 à 10 jours ouvrés', '20 500 FCFA', 2, 'PUBLIEE'),

(3, 'Carte nationale d\'identité', 'Identité et documents personnels',
 'Carte Nationale d\'Identité Biométrique CEDEAO sécurisée servant de pièce d\'identité officielle et de titre de voyage dans tout l\'espace CEDEAO (validité 10 ans).',
 'Être de nationalité sénégalaise et âgé d\'au moins 5 ans (obligatoire dès 15 ans). Présence physique requise.',
 '15 à 30 jours', 'Gratuit (1re demande) / 10 000 FCFA (duplicata)', 3, 'PUBLIEE'),

(4, 'Permis de conduire sénégalais', 'Identité et documents personnels',
 'Titre officiel autorisant la conduite de véhicules automobiles sur le territoire national et dans l\'espace UEMOA/CEDEAO (catégorie B et autres catégories).',
 'Avoir au moins 18 ans révolus et avoir réussi les épreuves théorique (Code) et pratique (Conduite).',
 '1 à 2 semaines après réussite', '10 000 FCFA (droits et timbre)', 4, 'PUBLIEE'),

(5, 'Certificat de nationalité', 'Identité et documents personnels',
 'Acte officiel délivré par le Président du Tribunal d\'Instance attestant juridiquement que le demandeur possède la nationalité sénégalaise.',
 'Être né de père ou de mère sénégalais(e), ou avoir acquis la nationalité sénégalaise par mariage, filiation ou naturalisation.',
 '48 à 72 heures', '1 500 FCFA', 1, 'PUBLIEE'),

-- Catégorie 2 : État civil et certificats (7 démarches)
(6, 'Extrait d\'acte de naissance', 'État civil et certificats',
 'Document officiel attestant la naissance d\'une personne, précisant la date, l\'heure, le lieu de naissance et la filiation.',
 'La naissance doit être enregistrée dans les registres du centre d\'état civil concerné. Fournir l\'année et le numéro d\'enregistrement.',
 'Immédiat à 24 heures', '200 à 500 FCFA (timbre communal)', 5, 'PUBLIEE'),

(7, 'Extrait d\'acte de mariage', 'État civil et certificats',
 'Document officiel délivré par l\'officier d\'état civil certifiant l\'union légale de deux conjoints et mentionnant le régime matrimonial choisi.',
 'Le mariage doit avoir été célébré ou constaté devant un officier d\'état civil sénégalais.',
 '24 heures', '500 FCFA (timbre communal)', 5, 'PUBLIEE'),

(8, 'Extrait d\'acte de décès', 'État civil et certificats',
 'Acte officiel constatant le décès d\'une personne, indispensable pour les formalités de succession, de pension et de clôture administrative.',
 'La déclaration de décès doit être faite par un parent ou mandataire muni du certificat médical de décès dans les délais légaux.',
 'Immédiat à 24 heures', '200 à 500 FCFA', 5, 'PUBLIEE'),

(9, 'Certificat de résidence', 'État civil et certificats',
 'Attestation officielle prouvant le lieu de résidence effective d\'un citoyen dans une commune ou un arrondissement donné.',
 'Résider effectivement dans la circonscription du commissariat, de la brigade de gendarmerie ou de la mairie sollicitée.',
 '24 à 48 heures', '500 à 1 000 FCFA', 6, 'PUBLIEE'),

(10, 'Certificat de célibat', 'État civil et certificats',
 'Document administratif attestant qu\'une personne n\'est liée par aucun mariage en cours au moment de la demande.',
 'Être majeur et produire un extrait d\'acte de naissance datant de moins de 3 mois sans mention marginale de mariage.',
 '24 heures', '500 FCFA', 5, 'PUBLIEE'),

(11, 'Certificat de bonne vie et mœurs', 'État civil et certificats',
 'Attestation délivrée par l\'autorité de police ou administrative certifiant la bonne moralité et l\'absence de troubles à l\'ordre public du demandeur.',
 'Présenter un casier judiciaire vierge récent et résider dans le ressort du commissariat.',
 '48 heures', '1 000 FCFA', 6, 'PUBLIEE'),

(12, 'Légalisation de signature', 'État civil et certificats',
 'Certification matérielle par l\'officier d\'état civil ou le maire que la signature apposée sur un acte sous seing privé appartient bien au signataire.',
 'Présence physique obligatoire du signataire muni de sa pièce d\'identité originale et du document à signer sur place.',
 'Immédiat', '200 à 500 FCFA par signature', 5, 'PUBLIEE'),

-- Catégorie 3 : Entreprises et commerce (4 démarches)
(13, 'Demande de NINEA', 'Entreprises et commerce',
 'Attribution du Numéro d\'Identification Nationale des Entreprises et des Associations, identifiant fiscal et statistique unique obligatoire au Sénégal.',
 'Exercer une activité économique, associative ou libérale légale sur le territoire sénégalais.',
 '24 à 48 heures', 'Gratuit (via guichet ANSD/APIX)', 7, 'PUBLIEE'),

(14, 'Demande de carte de commerçant', 'Entreprises et commerce',
 'Titre professionnel délivré par le Ministère du Commerce attestant de la qualité de commerçant régulier et permettant les opérations commerciales.',
 'Disposer d\'un RCCM et d\'un NINEA actifs et être en règle vis-à-vis de la réglementation commerciale.',
 '3 à 5 jours ouvrés', '10 000 FCFA', 8, 'PUBLIEE'),

(15, 'Création d\'une entreprise', 'Entreprises et commerce',
 'Procédure complète et centralisée au Guichet Unique (APIX) permettant d\'obtenir simultanément le RCCM, le NINEA et l\'immatriculation sociale en 48h.',
 'Avoir un gérant ou promoteur majeur, un objet social licite et un justificatif de siège social.',
 '48 heures ouvrées', '10 000 à 50 000 FCFA (selon forme juridique)', 9, 'PUBLIEE'),

(16, 'Inscription au RCCM', 'Entreprises et commerce',
 'Immatriculation officielle d\'une personne physique ou morale au Registre du Commerce et du Crédit Mobilier tenu par le Greffe du Tribunal de Commerce.',
 'Présenter un dossier complet comprenant les statuts ou la déclaration d\'activité et un casier judiciaire du dirigeant.',
 '24 à 48 heures', '10 000 FCFA (personne physique) / 25 000 FCFA (société)', 10, 'PUBLIEE'),

-- Catégorie 4 : Urbanisme et foncier (3 démarches)
(17, 'Permis de construire', 'Urbanisme et foncier',
 'Autorisation administrative obligatoire préalable à toute construction nouvelle, extension ou modification importante d\'un bâtiment.',
 'Être titulaire d\'un droit réel sur le terrain (titre foncier, bail, délibération) et fournir des plans visés par un architecte agréé.',
 '15 à 30 jours', 'Selon surface et barème communal', 11, 'PUBLIEE'),

(18, 'Demande de titre foncier', 'Urbanisme et foncier',
 'Procédure d\'immatriculation définitive d\'un immeuble ou terrain au Livre Foncier, conférant un droit de propriété définitif et inattaquable.',
 'Terrain borné, immatriculable et libre de tout litige foncier ; passage préalable devant la commission domaniale si nécessaire.',
 '2 à 6 mois', 'Droits d\'enregistrement et de conservation (barème DGID)', 12, 'PUBLIEE'),

(19, 'Certificat d\'urbanisme', 'Urbanisme et foncier',
 'Acte administratif renseignant sur les règles d\'urbanisme applicables à un terrain donné (constructibilité, hauteur autorisée, servitudes, voirie).',
 'Connaître la localisation exacte et les références cadastrales de la parcelle.',
 '7 à 15 jours ouvrés', '5 000 à 15 000 FCFA', 11, 'PUBLIEE'),

-- Catégorie 5 : Transport et véhicules (3 démarches)
(20, 'Demande de carte grise', 'Transport et véhicules',
 'Délivrance du certificat d\'immatriculation officiel d\'un véhicule neuf ou nouvellement importé autorisant sa mise en circulation au Sénégal.',
 'Véhicule régulièrement dédouané et conforme aux normes techniques en vigueur.',
 '3 à 7 jours ouvrés', 'Selon puissance fiscale du véhicule', 4, 'PUBLIEE'),

(21, 'Visite technique d\'un véhicule', 'Transport et véhicules',
 'Contrôle périodique obligatoire des organes de sécurité (freinage, éclairage, direction, pneus, émissions) d\'un véhicule en circulation.',
 'Présenter le véhicule en bon état de fonctionnement muni de sa carte grise originale et de l\'assurance en cours de validité.',
 'Immédiat (30 à 45 minutes)', '6 500 à 15 000 FCFA (selon catégorie)', 13, 'PUBLIEE'),

(22, 'Mutation de véhicule', 'Transport et véhicules',
 'Transfert officiel de propriété et mise à jour de la carte grise au nom du nouvel acquéreur suite à l\'achat ou la cession d\'un véhicule d\'occasion.',
 'Acte de vente légalisé entre l\'ancien et le nouveau propriétaire, carte grise originale et visite technique valide.',
 '3 à 5 jours ouvrés', 'Selon puissance fiscale + frais de mutation', 4, 'PUBLIEE');

-- 6. DEMARCHE_PIECE (Pièces associées pour les 22 démarches)
INSERT INTO `demarche_piece` (`id_demarche`, `id_piece`, `obligatoire`, `instructions`) VALUES
-- 1. Casier judiciaire
(1, 1, 1, 'Acte de naissance datant de moins de 3 mois.'),
(1, 2, 1, 'Photocopie de la CNI biométrique CEDEAO.'),
(1, 4, 1, 'Timbre fiscal de 500 FCFA.'),
-- 2. Passeport biométrique
(2, 2, 1, 'Original et photocopie de la CNI CEDEAO.'),
(2, 1, 1, 'Extrait de naissance datant de moins de 3 mois.'),
(2, 4, 1, 'Quittance de 20 000 FCFA + 500 FCFA de frais.'),
(2, 5, 1, 'Photos récentes conformes aux normes ICAO.'),
(2, 8, 0, 'Ancien passeport obligatoire en cas de renouvellement.'),
-- 3. Carte nationale d'identité
(3, 1, 1, 'Original de l\'acte de naissance ou certificat de nationalité.'),
(3, 6, 1, 'Certificat de résidence attestant le domicile.'),
(3, 4, 0, 'Quittance de 10 000 FCFA uniquement pour un duplicata.'),
-- 4. Permis de conduire sénégalais
(4, 2, 1, 'Copie légalisée de la CNI en cours de validité.'),
(4, 7, 1, 'Certificat médical d\'aptitude visuelle et physique.'),
(4, 5, 1, '3 photos d\'identité couleur récentes.'),
(4, 4, 1, 'Quittance des droits d\'examen et de titre.'),
-- 5. Certificat de nationalité
(5, 1, 1, 'Extrait de naissance du demandeur.'),
(5, 2, 1, 'Copie CNI d\'un des parents sénégalais.'),
(5, 4, 1, 'Timbre fiscal de 1 500 FCFA.'),
-- 6. Extrait d'acte de naissance
(6, 11, 1, 'Volet de naissance ou références (numéro et année de registre).'),
(6, 2, 0, 'Pièce d\'identité du demandeur si adulte.'),
(6, 4, 1, 'Timbre communal de 200 à 500 FCFA.'),
-- 7. Extrait d'acte de mariage
(7, 11, 1, 'Livret de famille ou référence de l\'acte de mariage.'),
(7, 2, 1, 'Copie de la CNI d\'un des époux.'),
(7, 4, 1, 'Timbre communal de 500 FCFA.'),
-- 8. Extrait d'acte de décès
(8, 12, 1, 'Certificat médical de constatation de décès.'),
(8, 2, 1, 'CNI du défunt (si disponible) et du déclarant.'),
(8, 4, 1, 'Timbre communal.'),
-- 9. Certificat de résidence
(9, 2, 1, 'Original et copie de la CNI.'),
(9, 9, 1, 'Facture récente SENELEC/SEN\'EAU ou contrat de bail / attestation d\'hébergement.'),
(9, 4, 1, 'Timbre fiscal requis.'),
-- 10. Certificat de célibat
(10, 1, 1, 'Extrait d\'acte de naissance de moins de 3 mois sans mention de mariage.'),
(10, 2, 1, 'Copie de la CNI en cours de validité.'),
(10, 4, 1, 'Timbre communal de 500 FCFA.'),
-- 11. Certificat de bonne vie et mœurs
(11, 2, 1, 'Copie de la CNI CEDEAO.'),
(11, 6, 1, 'Certificat de résidence récent.'),
(11, 10, 1, 'Demande adressée au Commissaire ou au Maire.'),
-- 12. Légalisation de signature
(12, 13, 1, 'Document original à signer devant l\'agent municipal.'),
(12, 2, 1, 'Original de la pièce d\'identité du signataire.'),
(12, 4, 1, 'Timbre communal de légalisation.'),
-- 13. Demande de NINEA
(13, 2, 1, 'Copie de la CNI ou passeport du promoteur / dirigeant.'),
(13, 14, 0, 'Statuts ou récépissé si personne morale / association.'),
(13, 9, 1, 'Justificatif de localisation / adresse professionnelle.'),
-- 14. Demande de carte de commerçant
(14, 2, 1, 'Copie de la CNI du commerçant.'),
(14, 5, 1, '2 photos d\'identité récentes.'),
(14, 14, 1, 'Extrait du RCCM et avis d\'immatriculation NINEA.'),
(14, 4, 1, 'Quittance de paiement des droits (10 000 FCFA).'),
-- 15. Création d'une entreprise
(15, 2, 1, 'Copie des pièces d\'identité des associés et du gérant.'),
(15, 14, 1, 'Statuts de la société ou déclaration d\'activité.'),
(15, 15, 1, 'Attestation de versement du capital social (ou déclaration sur l\'honneur).'),
(15, 9, 1, 'Contrat de bail commercial ou attestation de domiciliation.'),
-- 16. Inscription au RCCM
(16, 2, 1, 'Pièce d\'identité et extrait de casier judiciaire du dirigeant (< 3 mois).'),
(16, 14, 1, 'Deux exemplaires des statuts ou du formulaire de déclaration.'),
(16, 4, 1, 'Quittance des frais de greffe.'),
-- 17. Permis de construire
(17, 16, 1, 'Copie du titre foncier, bail ou acte d\'attribution du terrain.'),
(17, 17, 1, 'Dossier de plans complets (architecte agréé + note de calcul).'),
(17, 2, 1, 'Pièce d\'identité du maître d\'ouvrage.'),
-- 18. Demande de titre foncier
(18, 10, 1, 'Demande d\'immatriculation adressée au Conservateur de la Propriété Foncière.'),
(18, 16, 1, 'Acte administratif d\'attribution, bail ou certificat administratif.'),
(18, 17, 1, 'Plan de bornage / plan cadastral délimité par un géomètre agréé.'),
(18, 2, 1, 'Copie de la pièce d\'identité du requérant.'),
-- 19. Certificat d'urbanisme
(19, 10, 1, 'Demande précisant l\'objet du projet et l\'adresse du terrain.'),
(19, 16, 1, 'Justificatif du titre d\'occupation ou références cadastrales.'),
(19, 17, 1, 'Plan de situation du terrain.'),
-- 20. Demande de carte grise
(20, 18, 1, 'Certificat de mise à la consommation / attestation douanière.'),
(20, 20, 1, 'Facture d\'achat ou acte de cession du véhicule.'),
(20, 2, 1, 'Pièce d\'identité ou NINEA (si société) du propriétaire.'),
(20, 4, 1, 'Quittance de paiement des droits fiscaux d\'immatriculation.'),
-- 21. Visite technique d'un véhicule
(21, 20, 1, 'Carte grise originale du véhicule.'),
(21, 2, 1, 'Attestation d\'assurance automobile en cours de validité.'),
(21, 4, 1, 'Reçu des frais de contrôle technique.'),
-- 22. Mutation de véhicule
(22, 20, 1, 'Carte grise originale + acte de vente légalisé signé par les deux parties.'),
(22, 19, 1, 'Certificat de visite technique en cours de validité.'),
(22, 2, 1, 'Copies CNI de l\'acheteur et du vendeur.'),
(22, 4, 1, 'Quittance des droits de mutation.');

-- 7. ÉTAPES DES 22 DÉMARCHES
INSERT INTO `etape` (`id`, `titre`, `description`, `ordre`, `id_demarche`) VALUES
-- 1. Extrait de casier judiciaire
(1, 'Préparation des pièces', 'Se munir de l\'acte de naissance (< 3 mois), CNI et timbre fiscal de 500 FCFA.', 1, 1),
(2, 'Dépôt au greffe', 'Déposer la demande au guichet du Tribunal d\'Instance compétent.', 2, 1),
(3, 'Vérification du registre', 'Le greffe consulte le casier judiciaire centralisé.', 3, 1),
(4, 'Retrait du bulletin n°3', 'Récupération du document signé au guichet.', 4, 1),
-- 2. Passeport biométrique
(5, 'Paiement de la quittance', 'Régler les 20 000 FCFA de timbre + 500 FCFA de quittance.', 1, 2),
(6, 'Constitution du dossier', 'Rassembler CNI CEDEAO, acte de naissance récent et photos ICAO.', 2, 2),
(7, 'Enrôlement biométrique', 'Prise des empreintes digitales et photo au centre DPAF.', 3, 2),
(8, 'Retrait du passeport', 'Récupération personnelle du passeport biométrique après notification.', 4, 2),
-- 3. Carte nationale d'identité
(9, 'Réunion des justificatifs', 'Acte de naissance / certificat de nationalité et certificat de résidence.', 1, 3),
(10, 'Enrôlement en centre DAF', 'Prise de données biométriques dans un centre d\'instruction.', 2, 3),
(11, 'Production et retrait', 'Remise du récépissé et retrait de la carte CEDEAO disponible.', 3, 3),
-- 4. Permis de conduire sénégalais
(12, 'Inscription en auto-école', 'Suivi de la formation théorique et pratique et constitution du dossier médical.', 1, 4),
(13, 'Examen du Code et de la Conduite', 'Validation des deux épreuves devant les inspecteurs des Transports Terrestres.', 2, 4),
(14, 'Retrait du titre définitif', 'Délivrance de l\'attestation provisoire puis du permis sécurisé.', 3, 4),
-- 5. Certificat de nationalité
(15, 'Préparation du dossier de filiation', 'Rassembler acte de naissance du demandeur et CNI des parents.', 1, 5),
(16, 'Dépôt au Tribunal d\'Instance', 'Soumission avec timbre fiscal de 1 500 FCFA.', 2, 5),
(17, 'Signature et retrait', 'Signature du Président du Tribunal et remise du certificat.', 3, 5),
-- 6. Extrait d'acte de naissance
(18, 'Identification du registre', 'Présenter le numéro d\'acte et l\'année au guichet d\'état civil.', 1, 6),
(19, 'Timbrage et impression', 'Vérification dans le registre et apposition du timbre communal.', 2, 6),
(20, 'Délivrance de l\'extrait', 'Remise immédiate de l\'extrait signé par l\'officier d\'état civil.', 3, 6),
-- 7. Extrait d'acte de mariage
(21, 'Demande au centre d\'état civil', 'Se présenter au centre où le mariage a été enregistré.', 1, 7),
(22, 'Vérification et retrait', 'Contrôle du livret de famille et délivrance de l\'extrait.', 2, 7),
-- 8. Extrait d'acte de décès
(23, 'Constat médical', 'Obtenir le certificat médical de décès.', 1, 8),
(24, 'Déclaration à l\'état civil', 'Enregistrement sur le registre des décès et délivrance des volets.', 2, 8),
-- 9. Certificat de résidence
(25, 'Justification du domicile', 'Réunir facture d\'eau/électricité ou bail et pièce d\'identité.', 1, 9),
(26, 'Enregistrement au commissariat', 'Vérification de l\'adresse et délivrance du certificat tamponné.', 2, 9),
-- 10. Certificat de célibat
(27, 'Fourniture d\'acte de naissance', 'Présenter un extrait récent de moins de 3 mois.', 1, 10),
(28, 'Délivrance à la mairie', 'Vérification d\'absence de mention de mariage et signature.', 2, 10),
-- 11. Certificat de bonne vie et mœurs
(29, 'Dépôt de la demande', 'Fournir CNI, certificat de résidence et demande motivée.', 1, 11),
(30, 'Enquête de moralité sommaire', 'Vérification administrative et remise du certificat.', 2, 11),
-- 12. Légalisation de signature
(31, 'Présentation au guichet', 'Se présenter personnellement avec le document non encore signé.', 1, 12),
(32, 'Signature devant l\'agent', 'Apposition de la signature devant l\'officier et certification.', 2, 12),
-- 13. Demande de NINEA
(33, 'Remplissage du formulaire', 'Renseigner l\'activité principale, forme juridique et adresse.', 1, 13),
(34, 'Traitement ANSD / BCE', 'Validation des informations et attribution de l\'identifiant NINEA.', 2, 13),
-- 14. Demande de carte de commerçant
(35, 'Dépôt à la Direction du Commerce', 'Fournir RCCM, NINEA, photos et quittance.', 1, 14),
(36, 'Édition de la carte', 'Retrait de la carte professionnelle de commerçant.', 2, 14),
-- 15. Création d'une entreprise
(37, 'Rédaction des statuts', 'Établissement des statuts (chez notaire ou sous seing privé selon SARL/EI).', 1, 15),
(38, 'Dépôt au Guichet Unique APIX', 'Dépôt du dossier unifié pour RCCM, NINEA et déclaration d\'établissement.', 2, 15),
(39, 'Retrait du pack créateur', 'Récupération en 48h du RCCM et du NINEA.', 3, 15),
-- 16. Inscription au RCCM
(40, 'Vérification du nom commercial', 'Contrôle de disponibilité de la dénomination sociale au greffe.', 1, 16),
(41, 'Dépôt au Greffe du Tribunal de Commerce', 'Enregistrement et attribution du numéro RCCM.', 2, 16),
-- 17. Permis de construire
(42, 'Élaboration des plans', 'Conception du dossier technique par un architecte agréé.', 1, 17),
(43, 'Dépôt à l\'Urbanisme / Mairie', 'Soumission du dossier complet pour instruction technique.', 2, 17),
(44, 'Commission et délivrance', 'Avis des services techniques et signature de l\'arrêté de permis de construire.', 3, 17),
-- 18. Demande de titre foncier
(45, 'Requête d\'immatriculation', 'Dépôt du dossier de propriété et plan de géomètre à la Conservation Foncière.', 1, 18),
(46, 'Publicité et bornage contradictoire', 'Publication au Journal Officiel et bornage sur site sans opposition.', 2, 18),
(47, 'Création du Titre Foncier', 'Inscription au Livre Foncier et remise de la copie du titre.', 3, 18),
-- 19. Certificat d'urbanisme
(48, 'Localisation cadastrale', 'Joindre le plan de situation et la demande d\'information.', 1, 19),
(49, 'Analyse réglementaire', 'Vérification du Plan Directeur d\'Urbanisme et délivrance du certificat.', 2, 19),
-- 20. Demande de carte grise
(50, 'Vérification douanière', 'Contrôle du certificat de mise à la consommation et de la facture.', 1, 20),
(51, 'Liquidation des droits', 'Paiement des taxes d\'immatriculation selon la puissance fiscale.', 2, 20),
(52, 'Attribution du numéro et carte', 'Édition et retrait de la carte grise officielle.', 3, 20),
-- 21. Visite technique d'un véhicule
(53, 'Présentation au centre CCTVA', 'Contrôle des papiers et passage du véhicule sur la ligne d\'inspection.', 1, 21),
(54, 'Remise du certificat et vignette', 'Délivrance du procès-verbal de conformité apposé sur le pare-brise.', 2, 21),
-- 22. Mutation de véhicule
(55, 'Légalisation de l\'acte de vente', 'Signature et légalisation du contrat de cession entre vendeur et acheteur.', 1, 22),
(56, 'Dépôt aux Transports Terrestres', 'Dépôt de l\'ancienne carte grise, visite technique et quittance.', 2, 22),
(57, 'Édition de la nouvelle carte grise', 'Retrait du certificat d\'immatriculation actualisé au nom de l\'acquéreur.', 3, 22);

-- 8. DOSSIERS DE DÉMONSTRATION
INSERT INTO `dossier` (`id`, `numero_suivi`, `date_creation`, `date_depot`, `statut`, `motif_rejet`, `notes`, `id_utilisateur`, `id_demarche`, `id_agent`) VALUES
(1, 'STD-2026-00001', '2026-11-20 09:30:00', '2026-11-20 10:15:00', 'ACCEPTE', NULL, 'Dossier complet, timbre validé.', 5, 1, 4),
(2, 'STD-2026-00002', '2026-11-22 14:00:00', '2026-11-22 15:30:00', 'COMPLEMENT_DEMANDE', NULL, 'Photo floue et acte de naissance de plus de 3 mois.', 5, 2, 3),
(3, 'STD-2026-00003', '2026-11-24 11:00:00', '2026-11-24 11:20:00', 'EN_VERIFICATION', NULL, 'Dépôt physique enregistré au guichet.', 5, 3, NULL);

-- 9. DOCUMENTS FOURNIS ASSOCIÉS AUX DOSSIERS
INSERT INTO `document_fourni` (`id`, `chemin_fichier`, `date_depot`, `statut_verification`, `commentaire`, `id_dossier`, `id_piece`) VALUES
(1, 'acte_naissance_ob.pdf', '2026-11-20 10:15:00', 'CONFORME', 'Acte conforme et lisible.', 1, 1),
(2, 'cni_ob.pdf', '2026-11-20 10:15:00', 'CONFORME', 'CNI valide jusqu\'en 2030.', 1, 2),
(3, 'timbre_500.pdf', '2026-11-20 10:15:00', 'CONFORME', 'Timbre vérifié.', 1, 4),
(4, 'acte_ancien.pdf', '2026-11-22 15:30:00', 'NON_CONFORME', 'Acte périmé datant de 2024. Veuillez fournir un acte de moins de 3 mois.', 2, 1),
(5, 'photo_ob.jpg', '2026-11-22 15:30:00', 'A_COMPLETER', 'Fond non blanc, visage partiellement ombré.', 2, 5);

-- 10. HISTORIQUE DES DOSSIERS
INSERT INTO `historique` (`id`, `ancien_statut`, `nouveau_statut`, `commentaire`, `date_action`, `id_dossier`, `id_utilisateur`) VALUES
(1, 'BROUILLON', 'DEPOSE', 'Dépôt du dossier par l\'usager.', '2026-11-20 10:15:00', 1, 5),
(2, 'DEPOSE', 'EN_VERIFICATION', 'Prise en charge par le greffe.', '2026-11-20 11:00:00', 1, 4),
(3, 'EN_VERIFICATION', 'ACCEPTE', 'Casier vierge, document délivré au citoyen.', '2026-11-21 16:30:00', 1, 4),
(4, 'BROUILLON', 'DEPOSE', 'Dépôt de la demande de passeport.', '2026-11-22 15:30:00', 2, 5),
(5, 'DEPOSE', 'EN_VERIFICATION', 'Début de l\'instruction du dossier.', '2026-11-23 09:15:00', 2, 3),
(6, 'EN_VERIFICATION', 'COMPLEMENT_DEMANDE', 'Pièces rejetées : Acte de naissance périmé et photo non conforme.', '2026-11-23 10:30:00', 2, 3),
(7, 'BROUILLON', 'DEPOSE', 'Dossier CNI déposé en ligne.', '2026-11-24 11:20:00', 3, 5),
(8, 'DEPOSE', 'EN_VERIFICATION', 'Transmission au centre d\'enrôlement.', '2026-11-24 14:00:00', 3, 1);

-- 11. NOTIFICATIONS
INSERT INTO `notification` (`id`, `titre`, `message`, `date_creation`, `est_lue`, `id_utilisateur`, `id_dossier`) VALUES
(1, 'Dossier accepté', 'Votre demande de Casier Judiciaire (STD-2026-00001) a été acceptée. Vous pouvez retirer votre document.', '2026-11-21 16:30:00', 1, 5, 1),
(2, 'Complément de pièces requis', 'Des pièces de votre dossier de Passeport (STD-2026-00002) sont non conformes. Veuillez consulter le détail.', '2026-11-23 10:30:00', 0, 5, 2),
(3, 'Dossier en cours d\'examen', 'Votre demande de CNI CEDEAO (STD-2026-00003) est passée au statut En vérification.', '2026-11-24 14:00:00', 0, 5, 3);

-- 12. FOIRE AUX QUESTIONS (FAQ) — Synchronisée avec les 5 catégories et 22 démarches
INSERT INTO `faq` (`id`, `categorie`, `question`, `reponse`, `publiee`, `id_service`, `ordre`) VALUES
-- Catégorie 1 : Identité et documents personnels
(1, 'Identité et documents personnels',
 'Comment obtenir un duplicata en cas de perte de la Carte nationale d\'identité ?',
 'Il faut d\'abord faire une déclaration de perte auprès d\'un commissariat de police ou d\'une brigade de gendarmerie, puis se présenter dans un centre de la DAF muni du certificat de perte, d\'une quittance de 10 000 FCFA et d\'un justificatif de domicile.', 1, 3, 1),
(2, 'Identité et documents personnels',
 'Puis-je me faire représenter pour l\'enrôlement du Passeport biométrique ?',
 'Non, la présence physique du demandeur est strictement obligatoire lors du dépôt au centre DPAF pour la capture des empreintes digitales et la prise de photo biométrique aux normes ICAO. La quittance s\'élève à 20 500 FCFA.', 1, 2, 2),
(3, 'Identité et documents personnels',
 'Où demander mon Extrait de casier judiciaire ou mon Certificat de nationalité ?',
 'Les deux documents relèvent du Greffe du Tribunal d\'Instance : celui de votre lieu de naissance (si vous êtes né au Sénégal) ou le Tribunal compétent pour les Sénégalais nés à l\'étranger. Prévoyez un timbre fiscal de 500 FCFA pour le casier et 1 500 FCFA pour la nationalité.', 1, 1, 3),
(4, 'Identité et documents personnels',
 'Quelles sont les conditions pour obtenir le Permis de conduire sénégalais ?',
 'Il faut être âgé d\'au moins 18 ans révolus, fournir un certificat médical d\'aptitude visuelle et physique, une copie de la CNI et réussir les examens du Code et de la Conduite auprès de la Division Régionale des Transports Terrestres.', 1, 4, 4),

-- Catégorie 2 : État civil et certificats
(5, 'État civil et certificats',
 'Quelle est la durée de validité d\'un Extrait d\'acte de naissance (ou mariage / décès) ?',
 'Pour la quasi-totalité des démarches officielles au Sénégal, l\'extrait ou copie littérale d\'acte de naissance (ainsi que de mariage ou de célibat) doit dater de moins de trois (3) mois au moment du dépôt physique.', 1, 5, 5),
(6, 'État civil et certificats',
 'Où et comment obtenir un Certificat de résidence ou un Certificat de bonne vie et mœurs ?',
 'Ces certificats sont délivrés par le Commissariat de Police ou la Brigade de Gendarmerie de votre lieu de résidence (ou parfois en mairie). Pour la résidence, munissez-vous de votre CNI et d\'une facture SENELEC/SEN\'EAU ou contrat de bail ; pour bonne vie et mœurs, ajoutez votre CNI et un certificat de résidence.', 1, 6, 6),
(7, 'État civil et certificats',
 'Comment obtenir un Certificat de célibat ?',
 'Présentez au Centre d\'État Civil un extrait d\'acte de naissance datant de moins de 3 mois ne portant aucune mention marginale de mariage, accompagné de votre CNI et d\'un timbre communal de 500 FCFA.', 1, 5, 7),
(8, 'État civil et certificats',
 'Puis-je légaliser une signature déjà apposée à l\'avance sur un document ?',
 'Non. Pour une Légalisation de signature, le signataire doit se présenter physiquement à la mairie avec le document non signé et sa pièce d\'identité originale, puis signer directement devant l\'agent municipal.', 1, 5, 8),

-- Catégorie 3 : Entreprises et commerce
(9, 'Entreprises et commerce',
 'Quelle est la différence entre la Création d\'une entreprise (APIX), le RCCM et le NINEA ?',
 'Le RCCM est l\'immatriculation juridique au Greffe du Tribunal de Commerce, tandis que le NINEA est l\'identifiant fiscal et statistique attribué par l\'ANSD. La procédure « Création d\'une entreprise » au Guichet Unique APIX permet d\'obtenir les deux simultanément en 48 heures.', 1, 9, 9),
(10, 'Entreprises et commerce',
 'La Demande de NINEA est-elle payante ?',
 'Non, l\'attribution du NINEA par l\'ANSD (ou via le Guichet Unique APIX) est gratuite. Vous devez fournir votre CNI, un justificatif de domiciliation et, pour les sociétés/associations, les statuts ou le récépissé.', 1, 7, 10),
(11, 'Entreprises et commerce',
 'Qui doit demander une Carte de commerçant ?',
 'Toute personne physique ou morale exerçant une activité commerciale régulière au Sénégal peut solliciter une carte professionnelle de commerçant auprès de la Direction du Commerce Intérieur, sur présentation du RCCM, du NINEA et d\'une quittance de 10 000 FCFA.', 1, 8, 11),

-- Catégorie 4 : Urbanisme et foncier
(12, 'Urbanisme et foncier',
 'Quelle est la différence entre le Certificat d\'urbanisme et le Permis de construire ?',
 'Le Certificat d\'urbanisme renseigne au préalable sur les règles applicables à un terrain (constructibilité, hauteur, servitudes), alors que le Permis de construire est l\'autorisation obligatoire avant de démarrer les travaux, sur la base de plans signés par un architecte agréé.', 1, 11, 12),
(13, 'Urbanisme et foncier',
 'Combien de temps prend une Demande de titre foncier à la DGID ?',
 'La procédure d\'immatriculation au Livre Foncier (Conservation Foncière / DGID) dure généralement entre 2 et 6 mois car elle inclut la vérification domaniale, la publication légale et le bornage contradictoire par un géomètre agréé.', 1, 12, 13),

-- Catégorie 5 : Transport et véhicules
(14, 'Transport et véhicules',
 'Quand faut-il faire une Demande de carte grise ou une Mutation de véhicule ?',
 'La Demande de carte grise concerne la première immatriculation au Sénégal (véhicule neuf ou importé avec certificat de mise à la consommation douanier). La Mutation de véhicule s\'applique lors de l\'achat d\'un véhicule d\'occasion déjà immatriculé au Sénégal, avec acte de vente légalisé.', 1, 4, 14),
(15, 'Transport et véhicules',
 'Quels documents présenter pour la Visite technique d\'un véhicule ?',
 'Présentez votre véhicule au Centre de Contrôle Technique (CCTVA) muni de l\'original de la carte grise, de l\'attestation d\'assurance automobile en cours de validité et du reçu des frais de contrôle (6 500 à 15 000 FCFA selon la catégorie).', 1, 13, 15),

-- Général
(16, 'Général',
 'Quels sont les horaires d\'ouverture des guichets administratifs au Sénégal ?',
 'Les services publics sénégalais sont généralement ouverts du lundi au vendredi, de 08h00 à 13h30 et de 14h30 à 17h00 (le vendredi : pause de 13h30 à 15h00 pour la prière).', 1, NULL, 16),
(17, 'Général',
 'Comment suivre l\'évolution de mon dossier après le dépôt physique ?',
 'Enregistrez votre dossier depuis le catalogue (ou demandez à l\'agent du guichet de le saisir). Vous obtiendrez un numéro de suivi unique au format STD-2026-XXXXX et recevrez des notifications internes à chaque étape, ainsi qu\'un récépissé PDF téléchargeable.', 1, NULL, 17);
