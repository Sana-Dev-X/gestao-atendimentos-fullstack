import { provideZonelessChangeDetection } from '@angular/core';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { App } from './app';

describe('App', () => {
  beforeEach(async () => {
    sessionStorage.clear();
    await TestBed.configureTestingModule({
      imports: [App],
      providers: [provideZonelessChangeDetection(), provideHttpClient(), provideHttpClientTesting()]
    }).compileComponents();
  });

  it('deve criar a aplicação', () => {
    const fixture = TestBed.createComponent(App);
    expect(fixture.componentInstance).toBeTruthy();
  });

  it('deve apresentar a tela de acesso demonstrativo', () => {
    const fixture = TestBed.createComponent(App);
    fixture.detectChanges();
    const compiled = fixture.nativeElement as HTMLElement;
    expect(compiled.querySelector('h1')?.textContent).toContain('Clara Gestão');
  });

  it('deve abrir a edição preenchida a partir do ícone do profissional', async () => {
    sessionStorage.setItem('clara-demo-auth', btoa('admin:admin123'));
    const fixture = TestBed.createComponent(App);
    const http = TestBed.inject(HttpTestingController);
    fixture.detectChanges();

    http.expectOne('/api/dashboard').flush({ totalClientes: 0, profissionaisAtivos: 1, atendimentosAgendados: 0, atendimentosConcluidos: 0, receitaConcluida: 0 });
    http.expectOne('/api/clientes').flush([]);
    http.expectOne('/api/profissionais').flush([{ id: 1, nome: 'Dr. Bruno Alves', especialidade: 'Fisioterapia', ativo: true }]);
    http.expectOne('/api/atendimentos').flush([]);
    await new Promise(resolve => setTimeout(resolve, 0));
    await fixture.whenStable();

    fixture.componentInstance.view.set('profissionais');
    fixture.detectChanges();
    const compiled = fixture.nativeElement as HTMLElement;
    expect(fixture.componentInstance.profissionais().length).toBe(1);
    const button = compiled.querySelector<HTMLButtonElement>('.edit-button');
    expect(button?.getAttribute('aria-label')).toBe('Editar Dr. Bruno Alves');

    button!.click();
    fixture.detectChanges();
    await new Promise(resolve => setTimeout(resolve, 0));
    fixture.detectChanges();

    expect(fixture.componentInstance.profissionalEmEdicao()).toBe(1);
    const inputs = compiled.querySelectorAll<HTMLInputElement>('.professional-edit-form input');
    expect(inputs.length).toBe(2);
    expect(inputs[0].value).toBe('Dr. Bruno Alves');
    expect(inputs[1].value).toBe('Fisioterapia');
    expect(fixture.componentInstance.edicaoProfissional.ativo).toBeTrue();
    http.verify();
  });
});
