describe('Inscription', () => {
  beforeEach(() => {
    cy.visit('/register');
    cy.contains('Registration Form');
  });
 
  it('affiche le formulaire d’inscription', () => {
    cy.get('input[formcontrolname="firstName"]');
    cy.get('input[formcontrolname="lastName"]');
    cy.get('input[formcontrolname="login"]');
    cy.get('input[formcontrolname="password"]');
    cy.contains('button', 'Register');
  });
 
  it('affiche une erreur si le formulaire est vide', () => {
    cy.contains('button', 'Register').click();
    cy.contains('First Name is required');
  });
 
  it('redirige vers la page de connexion après une inscription réussie', () => {
    cy.intercept('POST', '/api/register', {
      statusCode: 200,
      body: {},
    }).as('registerUser');
 
    cy.get('input[formcontrolname="firstName"]').type('Jean');
    cy.get('input[formcontrolname="lastName"]').type('Dupont');
    cy.get('input[formcontrolname="login"]').type('jean');
    cy.get('input[formcontrolname="password"]').type('motdepasse');
    cy.contains('button', 'Register').click();
 
    cy.wait('@registerUser');
    cy.url().should('include', '/login');
  });
 
  it('affiche un message si le login existe déjà', () => {
    cy.intercept('POST', '/api/register', {
      statusCode: 409,
      body: {},
    });
 
    cy.get('input[formcontrolname="firstName"]').type('Jean');
    cy.get('input[formcontrolname="lastName"]').type('Dupont');
    cy.get('input[formcontrolname="login"]').type('deja_pris');
    cy.get('input[formcontrolname="password"]').type('motdepasse');
    cy.contains('button', 'Register').click();
 
    cy.contains('409');
    cy.contains('déjà utilisé');
  });
 
  it('permet de revenir à l’accueil via Annuler', () => {
    cy.contains('button', 'Cancel').click();
    cy.url().should('not.include', '/register');
    cy.contains('Bienvenue');
  });
});