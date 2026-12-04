describe('Connexion', () => {
  beforeEach(() => {
    cy.visit('/login');
  });
 
  it('affiche le formulaire', () => {
    cy.contains('Connexion');
    cy.get('input[formcontrolname="login"]');
    cy.get('input[formcontrolname="password"]');
  });
 
  it('affiche une erreur si le formulaire est vide', () => {
    cy.contains('button', 'Se connecter').click();
    cy.contains('Merci de remplir le formulaire de connexion');
  });
 
  it('redirige vers le dashboard après une connexion réussie', () => {
    cy.intercept('POST', '/api/login', {
      statusCode: 200,
      body: 'fake-jwt-token',
    }).as('loginRequest');
 
    cy.get('input[formcontrolname="login"]').type('admin');
    cy.get('input[formcontrolname="password"]').type('password');
    cy.contains('button', 'Se connecter').click();
 
    cy.wait('@loginRequest');
    cy.url().should('include', '/dashboard');
    cy.contains('espace personnel');
  });
});