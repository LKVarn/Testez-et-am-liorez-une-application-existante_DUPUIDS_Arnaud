describe('Création d’un étudiant', () => {
  beforeEach(() => {
    cy.intercept('POST', '/api/login', {
      statusCode: 200,
      body: 'fake-jwt-token',
    });
 
    cy.visit('/login');
    cy.get('input[formcontrolname="login"]').type('admin');
    cy.get('input[formcontrolname="password"]').type('password');
    cy.contains('button', 'Se connecter').click();
    cy.url().should('include', '/dashboard');
 
    cy.visit('/dashboard/userList/create');
    cy.contains('Ajouter un étudiant');
  });
 
  it('affiche le formulaire de création', () => {
    cy.get('#firstName');
    cy.get('#lastName');
    cy.get('#section');
    cy.contains('button', 'Créer');
  });
 
  it('affiche une erreur si le formulaire est vide', () => {
    cy.contains('button', 'Créer').click();
    cy.contains('Le prénom est obligatoire');
  });
 
  it('crée un étudiant et retourne à la liste', () => {
    cy.intercept('POST', '/api/student', {
      statusCode: 200,
      body: {},
    }).as('createStudent');
 
    cy.get('#firstName').type('Marie');
    cy.get('#lastName').type('Martin');
    cy.get('#section').type('6ème A');
    cy.contains('button', 'Créer').click();
 
    cy.wait('@createStudent').its('request.body').should('deep.equal', {
      firstName: 'Marie',
      lastName: 'Martin',
      section: '6ème A',
    });
 
    cy.url().should('include', '/dashboard/userList');
  });
});