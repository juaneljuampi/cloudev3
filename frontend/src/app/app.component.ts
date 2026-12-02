import { Component, Injector, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { HttpClient } from '@angular/common/http';
import { OidcSecurityService } from 'angular-auth-oidc-client';
import { environment } from '../environments/environment';

interface Pedido { id:number; cliente:string; producto:string; cantidad:number; total:number; estado:string; creado:string }
interface LoginResponse { access_token:string; user?:string }

@Component({
  selector:'app-root', standalone:true, imports:[CommonModule,FormsModule],
  template:`
  <main class="shell">
    <header>
      <div class="brand">P<span>360</span></div>
      <div><small>GESTIÓN DE VENTAS</small><h1>Pedidos 360</h1></div>
      <button *ngIf="authenticated" class="quiet header-action" (click)="logout()">Cerrar sesión</button>
    </header>
    <section class="hero">
      <div><p class="eyebrow">PANEL DE OPERACIONES</p><h2>Hola, {{userName || 'equipo'}} 👋</h2><p>Revisa y registra pedidos en un solo lugar.</p></div>
      <div class="stat"><span>Pedidos registrados</span><strong>{{orders.length}}</strong></div>
    </section>
    <section class="content" *ngIf="authenticated; else signin">
      <form (ngSubmit)="create()">
        <h3>Nuevo pedido</h3>
        <div class="fields">
          <label>Cliente<input name="cliente" [(ngModel)]="form.cliente" required placeholder="Nombre del cliente"></label>
          <label>Producto<input name="producto" [(ngModel)]="form.producto" required placeholder="Producto"></label>
          <label>Cantidad<input name="cantidad" [(ngModel)]="form.cantidad" type="number" min="1" required></label>
          <label>Total ($)<input name="total" [(ngModel)]="form.total" type="number" min="1" required></label>
        </div>
        <button class="primary" type="submit" [disabled]="busy">{{busy?'Guardando...':'Crear pedido'}}</button>
        <p class="message" *ngIf="message">{{message}}</p>
      </form>
      <section class="list">
        <div class="list-head"><h3>Pedidos recientes</h3><button class="quiet" type="button" (click)="load()">Actualizar ↻</button></div>
        <p class="empty" *ngIf="!orders.length">Todavía no hay pedidos. Crea el primero arriba.</p>
        <article class="order" *ngFor="let o of orders">
          <div class="order-icon">↗</div><div class="order-main"><strong>{{o.producto}}</strong><small>{{o.cliente}} · {{o.cantidad}} unidad(es)</small></div>
          <span class="pill">{{o.estado}}</span><b>{{o.total | currency:'CLP':'symbol-narrow':'1.0-0'}}</b>
        </article>
      </section>
    </section>
    <ng-template #signin>
      <section class="signin">
        <div class="lock">✦</div><h3>Iniciar sesión</h3>
        <p>Ingresa tu correo y contraseña para continuar.</p>
        <form (ngSubmit)="login()" #credentialsForm="ngForm">
          <label>Correo<input name="username" [(ngModel)]="credentials.username" type="email" autocomplete="username" required placeholder="nombre@correo.com"></label>
          <label>Contraseña<input name="password" [(ngModel)]="credentials.password" type="password" autocomplete="current-password" required placeholder="Contraseña"></label>
          <button class="primary" type="submit" [disabled]="loginBusy || credentialsForm.invalid">{{loginBusy?'Ingresando...':'Iniciar sesión'}}</button>
          <p class="message" role="alert" *ngIf="message">{{message}}</p>
        </form>
      </section>
    </ng-template>
    <footer>Pedidos 360 <span>·</span> Gestión de pedidos</footer>
  </main>`
})
export class AppComponent implements OnInit {
  private injector=inject(Injector);
  private http=inject(HttpClient);
  private get oidc(){return this.injector.get(OidcSecurityService,null);}
  readonly authMode=environment.authMode;
  authenticated=false;
  userName='';
  orders:Pedido[]=[];
  busy=false;
  loginBusy=false;
  message='';
  credentials={username:'',password:''};
  form={cliente:'',producto:'',cantidad:1,total:0};

  ngOnInit(){
    if(environment.authMode==='local'){
      this.authenticated=!!sessionStorage.getItem('pedidos360_token');
      this.userName=this.authenticated?'Usuario':'';
      if(this.authenticated)this.load();
      return;
    }
    this.oidc?.isAuthenticated$.subscribe(({isAuthenticated})=>{
      this.authenticated=isAuthenticated;
      if(isAuthenticated)this.load();
    });
    this.oidc?.getUserData().subscribe(userData=>{this.userName=userData?.name??'';});
  }

  login(){
    if(environment.authMode==='local'){
      this.loginBusy=true;
      this.message='';
      this.http.post<LoginResponse>(`${environment.apiUrl}/auth/login`,this.credentials).subscribe({
        next:r=>{
          sessionStorage.setItem('pedidos360_token',r.access_token);
          this.authenticated=true;
          this.userName=r.user??this.credentials.username;
          this.credentials={username:'',password:''};
          this.loginBusy=false;
          this.load();
        },
        error:error=>{
          this.message=error.status===401?'Correo o contraseña incorrectos.':'No se pudo conectar. Inténtalo nuevamente.';
          this.loginBusy=false;
        }
      });
      return;
    }
    this.oidc?.authorize();
  }

  logout(){
    if(environment.authMode==='local'){
      sessionStorage.removeItem('pedidos360_token');
      this.authenticated=false;
      this.userName='';
      this.orders=[];
      return;
    }
    this.oidc?.logoff().subscribe();
  }

  load(){
    this.http.get<Pedido[]>(`${environment.apiUrl}/pedidos`).subscribe({
      next:orders=>this.orders=orders.reverse(),
      error:()=>this.message='No se pudieron cargar los pedidos. Inténtalo nuevamente.'
    });
  }

  create(){
    this.busy=true;
    this.message='';
    this.http.post<Pedido>(`${environment.apiUrl}/pedidos`,this.form).subscribe({
      next:()=>{
        this.form={cliente:'',producto:'',cantidad:1,total:0};
        this.message='Pedido creado correctamente.';
        this.busy=false;
        this.load();
      },
      error:()=>{
        this.message='No se pudo guardar el pedido.';
        this.busy=false;
      }
    });
  }
}
