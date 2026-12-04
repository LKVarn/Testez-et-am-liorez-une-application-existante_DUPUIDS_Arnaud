// cypress/e2e/user-list.cy.ts

describe('Liste des étudiants', () => {
  const pageUrl = '/dashboard/userList'; // À adapter selon ta route Angular

  const mockStudents = [
    {
      id: 1,
      lastName: 'Dupont',
      firstName: 'Camille',
      section: 'Informatique',
      firstVisit: '2026-12-04T14:26:00.000Z',
    },
    {
      id: 2,
      lastName: 'Martin',
      firstName: 'Lucas',
      section: 'Mathématiques',
      firstVisit: '2026-11-18T09:15:00.000Z',
    },
  ];

  it('affiche le titre, le bouton d’ajout, les en-têtes et les lignes d’étudiants', () => {
    cy.intercept('GET', '**/api/students**', {
      statusCode: 200,
      body: mockStudents,
    }).as('getStudents');

    cy.visit(pageUrl);
    cy.wait('@getStudents');

    cy.get('h1.title').should('contain.text', 'EtuBlibliothèque');
    cy.contains('button.btnaction', 'Ajouter un étudiant').should('be.visible');

    cy.get('table.user-list-table thead th').then(($ths) => {
      const headers = [...$ths].map((el) => el.textContent?.trim());
      expect(headers).to.deep.equal(['Nom', 'Prénom', 'Section', 'Enregistré le', 'Actions']);
    });

    cy.get('table.user-list-table tbody tr').should('have.length', mockStudents.length);

    cy.get('table.user-list-table tbody tr')
      .first()
      .within(() => {
        cy.contains('td', 'Dupont').should('be.visible');
        cy.contains('td', 'Camille').should('be.visible');
        cy.contains('td', 'Informatique').should('be.visible');
        cy.get('td').eq(3).invoke('text').should('match', /\d{2}\/\d{2}\/\d{4} \d{2}:\d{2}/);

        cy.contains('button.btnaction', 'Modifier').should('be.visible');
        cy.contains('button.btnaction', 'Détails').should('be.visible');
        cy.contains('button.btnaction_delete', 'Supprimer').should('be.visible');
      });
  });

  it('navigue vers la création d’un étudiant au clic sur Ajouter un étudiant', () => {
    cy.intercept('GET', '**/api/students**', {
      statusCode: 200,
      body: mockStudents,
    }).as('getStudents');

    cy.visit(pageUrl);
    cy.wait('@getStudents');

    cy.contains('button.btnaction', 'Ajouter un étudiant').click();
    cy.url().should('include', '/dashboard/userList/create');
  });

  it('navigue vers la modification, les détails et la suppression avec queryParams', () => {
    cy.intercept('GET', '**/api/students**', {
      statusCode: 200,
      body: mockStudents,
    }).as('getStudents');

    // 1. Bouton Modifier
    cy.visit(pageUrl);
    cy.wait('@getStudents');
    cy.get('table.user-list-table tbody tr').first().contains('button', 'Modifier').click();
    cy.url().should('include', '/dashboard/userList/ModifyStudent/1');

    // 2. Bouton Détails
    cy.visit(pageUrl);
    cy.wait('@getStudents');
    cy.get('table.user-list-table tbody tr').first().contains('button', 'Détails').click();
    cy.url().should('include', '/dashboard/userList/details/1');

    // 3. Bouton Supprimer (avec queryParams confirmDelete=true)
    cy.visit(pageUrl);
    cy.wait('@getStudents');
    cy.get('table.user-list-table tbody tr').first().contains('button.btnaction_delete', 'Supprimer').click();
    cy.url().should('include', '/dashboard/userList/details/1').and('include', 'confirmDelete=true');
  });

  it('affiche un message d’erreur si le chargement de la liste échoue', () => {
    cy.intercept('GET', '**/api/students**', {
      statusCode: 500,
      body: { message: 'Erreur serveur' },
    }).as('getStudentsError');

    cy.visit(pageUrl);
    cy.wait('@getStudentsError');

    cy.get('div.error-message[role="alert"]').should('be.visible');
  });
});