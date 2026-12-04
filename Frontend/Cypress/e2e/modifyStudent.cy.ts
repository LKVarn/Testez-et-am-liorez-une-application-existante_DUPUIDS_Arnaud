describe('Modification d’un étudiant', () => {
  const student = {
    id: '42',
    firstName: 'Marie',
    lastName: 'Martin',
    section: '6ème A',
    firstVisit: '2024-01-15T10:00:00.000Z',
  };
 
  beforeEach(() => {
    cy.intercept('POST', '/api/login', {
      statusCode: 200,
      body: 'fake-jwt-token',
    });
 
    cy.intercept('GET', `/api/students/${student.id}`, {
      statusCode: 200,
      body: student,
    }).as('getStudent');
 
    cy.visit('/login');
    cy.get('input[formcontrolname="login"]').type('admin');
    cy.get('input[formcontrolname="password"]').type('password');
    cy.contains('button', 'Se connecter').click();
    cy.url().should('include', '/dashboard');
 
    cy.visit(`/dashboard/userList/ModifyStudent/${student.id}`);
    cy.wait('@getStudent');
    cy.contains('Modifier un étudiant');
  });
 
  it('affiche le formulaire prérempli', () => {
    cy.get('#firstName').should('have.value', 'Marie');
    cy.get('#lastName').should('have.value', 'Martin');
    cy.get('#section').should('have.value', '6ème A');
  });
 
  it('affiche une erreur si un champ obligatoire est vide', () => {
    cy.get('#firstName').clear();
    cy.contains('button', 'Confirmer').click();
    cy.contains('Le prénom est obligatoire');
  });
 
  it('modifie l’étudiant et retourne à la liste', () => {
    cy.intercept('PUT', `/api/students/${student.id}`, {
      statusCode: 200,
      body: {},
    }).as('updateStudent');
 
    cy.get('#section').clear().type('5ème B');
    cy.contains('button', 'Confirmer').click();
 
    cy.wait('@updateStudent').its('request.body').should('deep.equal', {
      firstName: 'Marie',
      lastName: 'Martin',
      section: '5ème B',
    });
 
    cy.url().should('include', '/dashboard/userList');
  });
 
  it('retourne à la liste sans enregistrer', () => {
    cy.contains('button', 'Retour à la liste').click();
    cy.url().should('include', '/dashboard/userList');
  });
 
  it('affiche une erreur si le chargement échoue', () => {
    cy.intercept('GET', `/api/students/99`, {
      statusCode: 500,
      body: {},
    });
 
    cy.visit('/dashboard/userList/ModifyStudent/99');
    cy.contains('Impossible de charger');
  });
});