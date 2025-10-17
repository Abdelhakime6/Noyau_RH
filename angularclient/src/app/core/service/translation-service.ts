import { Injectable } from '@angular/core';
import { BehaviorSubject } from 'rxjs';
import { en } from '../../../assets/translations/en';
import { fr } from '../../../assets/translations/fr';

export interface Translations {
  [key: string]: string;
}

@Injectable({
  providedIn: 'root'
})
export class TranslationService {
  private currentLanguage = new BehaviorSubject<string>('en'); 
  public currentLanguage$ = this.currentLanguage.asObservable();

  private translations: { [lang: string]: Translations } = {
    en:en,
    fr:fr
  }
   

  constructor() {
    // Check for saved language preference
    const savedLang = typeof window !== 'undefined' ? localStorage.getItem('selected-language') : null;
    if (savedLang && this.translations[savedLang]) {
      this.currentLanguage.next(savedLang);
    }
  }

  getAvailableLanguages(): Array<{code: string, name: string, flag: string}> {
    return [
      { code: 'en', name: 'English', flag: '🇺🇸' },
      { code: 'fr', name: 'Français', flag: '🇫🇷' },
    ];
  }

  /*setLanguage(lang: string): void {
    if (this.translations[lang]) {
      this.currentLanguage.next(lang);
      if (typeof window !== 'undefined') {
        localStorage.setItem('selected-language', lang);
      }
    }
  }*/

  getCurrentLanguage(): string {
    return this.currentLanguage.value;
  }

setLanguage(lang: string): void {
  console.log('TranslationService.setLanguage called with:', lang);
  console.log('Current language before change:', this.currentLanguage.value);
  
  if (this.translations[lang]) {
    this.currentLanguage.next(lang);
    console.log('Language changed to:', this.currentLanguage.value);
    
    if (typeof window !== 'undefined') {
      localStorage.setItem('selected-language', lang);
      console.log('Language saved to localStorage');
    }
  } else {
    console.error('Language not supported:', lang);
  }
}

translate(key: string, params?: any[]): string {
  const lang = this.getCurrentLanguage();
  console.log(`Translating "${key}" with language "${lang}"`);
  
  let translation = this.translations[lang]?.[key] || this.translations['en'][key] || key;
  console.log(`Translation result: "${translation}"`);
  
  if (params) {
    params.forEach((param, index) => {
      translation = translation.replace(`{${index}}`, param.toString());
    });
  }
  
  return translation;
}
  t(key: string, params?: any[]): string {
    return this.translate(key, params);
  }

  addLanguage(languageCode: string, translations: Translations): void {
    this.translations[languageCode] = translations;
  }

  isLanguageSupported(languageCode: string): boolean {
    return !!this.translations[languageCode];
  }

  getTranslation(key: string, fallback?: string): string {
    const translation = this.translate(key);
    return translation === key && fallback ? fallback : translation;
  }
}