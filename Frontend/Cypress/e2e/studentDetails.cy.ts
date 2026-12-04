describe('Détails d’un étudiant', () => {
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
 
    cy.visit('/login');
    cy.get('input[formcontrolname="login"]').type('admin');
    cy.get('input[formcontrolname="password"]').type('password');
    cy.contains('button', 'Se connecter').click();
    cy.url().should('include', '/dashboard');
  });
 
  it('affiche les informations de l’étudiant', () => {
    cy.intercept('GET', `/api/students/${student.id}`, {
      statusCode: 200,
      body: student,
    }).as('getStudent');
 
    cy.visit(`/dashboard/userList/details/${student.id}`);
    cy.wait('@getStudent');
 
    cy.contains('Détails de l’étudiant');
    cy.contains('Marie');
    cy.contains('Martin');
    cy.contains('6ème A');
    cy.contains('Modifier');
  });
 
  it('permet de revenir à la liste', () => {
    cy.intercept('GET', `/api/students/${student.id}`, {
      statusCode: 200,
      body: student,
    });
 
    cy.visit(`/dashboard/userList/details/${student.id}`);
    cy.contains('Retour à la liste des étudiants').click();
    cy.url().should('include', '/dashboard/userList');
  });
 
  it('affiche une erreur si le chargement échoue', () => {
    cy.intercept('GET', `/api/students/99`, {
      statusCode: 404,
      body: {},
    });
 
    cy.visit('/dashboard/userList/details/99');
    cy.contains('Impossible de charger');
  });
 
  it('supprime l’étudiant après confirmation', () => {
    cy.intercept('GET', `/api/students/${student.id}`, {
      statusCode: 200,
      body: student,
    });
 
    cy.intercept('DELETE', `/api/students/${student.id}`, {
      statusCode: 200,
      body: null,
    }).as('deleteStudent');
 
    cy.visit(`/dashboard/userList/details/${student.id}?confirmDelete=true`);
    cy.contains('Confirmer la suppression').click();
 
    cy.wait('@deleteStudent');
    cy.url().should('include', '/dashboard/userList');
  });
});