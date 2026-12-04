describe('Dashboard', () => {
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
 
  it('affiche le bouton vers la liste des utilisateurs', () => {
    cy.contains('Consulter la liste des utilisateurs');
  });
 
  it('ouvre la liste des étudiants', () => {
    cy.intercept('GET', '/api/students', {
      statusCode: 200,
      body: [],
    }).as('getStudents');
 
    cy.contains('Consulter la liste des utilisateurs').click();
    cy.url().should('include', '/dashboard/userList');
    cy.wait('@getStudents');
  });
});
