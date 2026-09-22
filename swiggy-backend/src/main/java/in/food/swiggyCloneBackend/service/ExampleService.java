package in.food.swiggyCloneBackend.service;

import in.food.swiggyCloneBackend.entity.Example;
import in.food.swiggyCloneBackend.repository.ExampleRepository;

import org.springframework.stereotype.Service;

import javax.swing.text.StyledEditorKit;
import java.util.List;
import java.util.Optional;

@Service
public class ExampleService {
    private ExampleRepository exampleRepository;

    public ExampleService(ExampleRepository exampleRepository){
        this.exampleRepository=exampleRepository;
    }
    public Example createExample(Example exampleReq) {

        Example exampleResp=exampleRepository.save(exampleReq);

        return  exampleResp;
    }

    public Example getExample(Long id){
        Optional<Example> exampleResp=exampleRepository.findById(id);
        if (exampleResp.isPresent()){
            return exampleResp.get();
        }
        return null;
    }

    public Example updateExample(Long id,Example exampleReq){
        Optional<Example> existingExample=exampleRepository.findById(id);
        if (existingExample.isEmpty()){
            return null;
        }
        Example exampleToSave=existingExample.get();
        exampleToSave.setName(exampleReq.getName());
        exampleToSave.setAge(exampleReq.getAge());
        exampleToSave.setDob(exampleReq.getDob());
        exampleToSave.setEmail(exampleReq.getEmail());
        return exampleRepository.save(exampleToSave);
    }

    public List<Example> getAllExample(){
    List<Example> exampleList=exampleRepository.findAll();
    return exampleList;
    }

    public Boolean deleteExample(Long id){
        Boolean isExample=exampleRepository.existsById(id);
        if(!isExample) return false;
        exampleRepository.deleteById(id);
        return true;
    }
}