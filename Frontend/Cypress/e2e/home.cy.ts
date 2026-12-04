describe('Page d’accueil', () => {
  it('affiche le titre et les boutons principaux', () => {
    cy.visit('/');
    cy.contains('Bienvenue');
    cy.contains('Se connecter');
    cy.contains('Créer un compte');
  });
 
  it('va sur la page de connexion', () => {
    cy.visit('/');
    cy.contains('Se connecter').click();
    cy.url().should('include', '/login');
    cy.contains('Connexion');
  });
 
  it('va sur la page d’inscription', () => {
    cy.visit('/');
    cy.contains('Créer un compte').click();
    cy.url().should('include', '/register');
    cy.contains('Registration Form');
  });
});