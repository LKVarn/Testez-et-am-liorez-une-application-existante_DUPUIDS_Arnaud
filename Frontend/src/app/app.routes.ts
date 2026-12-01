import { Routes } from '@angular/router';
import {RegisterComponent} from './pages/register/register.component';
import {AppComponent} from './app.component';
import {LoginComponent} from './pages/login/login.component';
import {HomeComponent} from './pages/home/home.component';
import {DashboardComponent} from './pages/dashboard/dashboard.component';
import { userListComponent } from './pages/userList/userList.component';
import { CreateStudentComponent } from './pages/createStudent/createStudent.component';
import { ModifyStudentComponent } from './pages/ModifyStudent/modifyStudent';
import { StudentDetailsComponent } from './pages/studentDetails/studentDetails.component';

export const routes: Routes = [
  {
    path: '',
    component: HomeComponent
  },
  {
    path: 'register',
    component: RegisterComponent
  },
  {
    path: 'login',
    component: LoginComponent
  },
    {
    path: 'dashboard',
    component: DashboardComponent
  },
  {
    path: 'dashboard/userList',
    component: userListComponent
  },
  {
    path: 'dashboard/userList/create',
    component: CreateStudentComponent
  },
  {
    path: 'dashboard/userList/ModifyStudent/:id',
    component: ModifyStudentComponent
  },
  {
    path: 'dashboard/userList/details/:id',
    component: StudentDetailsComponent
  }

];
