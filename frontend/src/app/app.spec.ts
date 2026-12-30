import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { App } from './app';

describe('App', () => {
  it('should create', () => {
    TestBed.configureTestingModule({ imports: [App], providers: [provideHttpClient()] });
    expect(TestBed.createComponent(App).componentInstance).toBeTruthy();
  });
});
